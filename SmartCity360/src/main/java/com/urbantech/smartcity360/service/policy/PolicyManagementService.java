package com.urbantech.smartcity360.service.policy;

import com.urbantech.smartcity360.dao.PolicyDAO;
import com.urbantech.smartcity360.dao.UserDAO;
import com.urbantech.smartcity360.dto.LoggedInUser;
import com.urbantech.smartcity360.dto.PolicyForm;
import com.urbantech.smartcity360.dto.PolicyTestForm;
import com.urbantech.smartcity360.exception.PolicyEvaluationException;
import com.urbantech.smartcity360.exception.PolicyParseException;
import com.urbantech.smartcity360.exception.ResourceNotFoundException;
import com.urbantech.smartcity360.exception.ValidationException;
import com.urbantech.smartcity360.model.PolicyEntity;
import com.urbantech.smartcity360.model.PolicyVersionEntity;
import com.urbantech.smartcity360.model.User;
import com.urbantech.smartcity360.model.enums.PolicyCategory;
import com.urbantech.smartcity360.util.AppConstants;
import com.urbantech.smartcity360.util.InputParser;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.*;

public class PolicyManagementService {

    private static final String NOTE_CREATED = "Policy created.";
    private static final String NOTE_EDITED = "Rule edited.";

    private final PolicyDAO policyDAO;
    private final UserDAO userDAO;
    private final PolicyInterpreterService interpreter;

    public PolicyManagementService() {
        this(new PolicyDAO(), new UserDAO(), new PolicyInterpreterService());
    }

    public PolicyManagementService(PolicyDAO policyDAO, UserDAO userDAO, PolicyInterpreterService interpreter) {
        this.policyDAO = policyDAO;
        this.userDAO = userDAO;
        this.interpreter = interpreter;
    }


    public List<PolicyRow> getRows() {
        return policyDAO.findAllWithCreator().stream().map(PolicyRow::of).toList();
    }

    public PolicyForm getForm(Long id) throws ResourceNotFoundException {
        PolicyEntity policy = findOrThrow(id);
        PolicyForm form = new PolicyForm();
        form.setId(String.valueOf(policy.getId()));
        form.setName(policy.getName());
        form.setCategory(policy.getCategory().name());
        form.setRuleText(policy.getRuleText());
        return form;
    }

    public PolicyTestForm newTestForm(String ruleText) {
        PolicyTestForm form = new PolicyTestForm();
        form.setRuleText(ruleText == null || ruleText.isBlank() ? AppConstants.DEFAULT_TEST_RULE : ruleText);
        for (PolicyVariable variable : PolicyVariable.values()) {
            double sample = variable.getSampleValue();
            form.getValues().put(variable.name(), sample == Math.rint(sample) ? String.valueOf((long) sample) : String.valueOf(sample));
        }
        form.setTime(AppConstants.DEFAULT_TEST_TIME);
        return form;
    }

    public PolicyTestForm newTestFormFor(Long policyId) throws ResourceNotFoundException {
        return newTestForm(findOrThrow(policyId).getRuleText());
    }


    public PolicyEntity save(PolicyForm form, LoggedInUser user) throws ValidationException {
        List<String> errors = new ArrayList<>();

        String name = InputParser.clean(form.getName());
        String rule = InputParser.clean(form.getRuleText());
        if (name.length() < AppConstants.POLICY_NAME_MIN || name.length() > AppConstants.POLICY_NAME_MAX) {
            errors.add(String.format("Policy name must be %d-%d characters.",
                    AppConstants.POLICY_NAME_MIN, AppConstants.POLICY_NAME_MAX));
        }
        PolicyCategory category = parseCategory(form.getCategory());
        if (category == null) {
            errors.add("Select a category.");
        }
        validateRule(rule, errors);

        PolicyEntity existing = null;
        if (!InputParser.clean(form.getId()).isEmpty()) {
            existing = InputParser.parseLong(form.getId()).flatMap(policyDAO::findByIdWithCreator).orElse(null);
            if (existing == null) {
                errors.add("Policy not found.");
            }
        }
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }

        User actor = userDAO.findById(user.getId()).orElse(null);
        return existing == null ? create(name, category, rule, actor) : update(existing, name, category, rule, actor);
    }

    private void validateRule(String rule, List<String> errors) {
        try {
            interpreter.parse(rule);
        } catch (PolicyParseException e) {
            errors.add("Rule: " + e.getMessage());
        }
    }

    private PolicyEntity create(String name, PolicyCategory category, String rule, User actor) {
        PolicyEntity policy = new PolicyEntity();
        policy.setName(name);
        policy.setCategory(category);
        policy.setRuleText(rule);
        policy.setActive(true);
        policy.setCurrentVersion(1);
        policy.setCreatedBy(actor);
        policy.setCreatedAt(LocalDateTime.now());
        return policyDAO.saveWithVersion(policy, versionRecord(1, rule, NOTE_CREATED, actor));
    }

    private PolicyEntity update(PolicyEntity policy, String name, PolicyCategory category, String rule, User actor) {
        boolean ruleChanged = !rule.equals(policy.getRuleText());
        policy.setName(name);
        policy.setCategory(category);
        policy.setUpdatedAt(LocalDateTime.now());

        PolicyVersionEntity version = null;
        if (ruleChanged) {
            int newVersion = policy.getCurrentVersion() + 1;
            policy.setRuleText(rule);
            policy.setCurrentVersion(newVersion);
            version = versionRecord(newVersion, rule, NOTE_EDITED, actor);
        }
        return policyDAO.updateWithVersion(policy, version);
    }

    private PolicyVersionEntity versionRecord(int versionNo, String rule, String note, User actor) {
        PolicyVersionEntity version = new PolicyVersionEntity();
        version.setVersionNo(versionNo);
        version.setRuleText(rule);
        version.setChangeNote(note);
        version.setChangedBy(actor);
        version.setChangedAt(LocalDateTime.now());
        return version;
    }

    public void setActive(Long id, boolean active) throws ResourceNotFoundException {
        if (id == null || policyDAO.updateActive(id, active) == 0) {
            throw new ResourceNotFoundException("Policy not found.");
        }
    }


    public PolicyTestResult test(PolicyTestForm form) throws ValidationException {
        List<String> errors = new ArrayList<>();
        Map<PolicyVariable, Double> values = parseValues(form, errors);
        LocalTime time = parseTime(form, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        try {
            return interpreter.evaluate(InputParser.clean(form.getRuleText()), new PolicyEvaluationContext(values, time));
        } catch (PolicyParseException | PolicyEvaluationException e) {
            throw new ValidationException(List.of(e.getMessage()));
        }
    }

    public List<PolicyCheckRow> checkAll(PolicyTestForm form) throws ValidationException {
        List<String> errors = new ArrayList<>();
        Map<PolicyVariable, Double> values = parseValues(form, errors);
        LocalTime time = parseTime(form, errors);
        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
        List<PolicyCheckRow> rows = new ArrayList<>();
        for (PolicyEntity policy : policyDAO.findActive()) {
            rows.add(checkOne(policy, values, time));
        }
        return rows;
    }

    private PolicyCheckRow checkOne(PolicyEntity policy, Map<PolicyVariable, Double> values, LocalTime time) {
        try {
            PolicyTestResult result = interpreter.evaluate(policy.getRuleText(), new PolicyEvaluationContext(values, time));
            return PolicyCheckRow.of(policy, result.isTriggered());
        } catch (PolicyParseException | PolicyEvaluationException e) {
            return PolicyCheckRow.failed(policy, e.getMessage());
        }
    }



    private PolicyEntity findOrThrow(Long id) throws ResourceNotFoundException {
        return policyDAO.findByIdWithCreator(id).orElseThrow(() -> new ResourceNotFoundException("Policy not found."));
    }

    private Map<PolicyVariable, Double> parseValues(PolicyTestForm form, List<String> errors) {
        Map<PolicyVariable, Double> values = new EnumMap<>(PolicyVariable.class);
        for (PolicyVariable variable : PolicyVariable.values()) {
            String text = form.getValues().get(variable.name());
            if (text == null || text.isBlank()) {
                continue;
            }
            Optional<Double> parsed = InputParser.parseDouble(text);
            if (parsed.isPresent()) {
                values.put(variable, parsed.get());
            } else {
                errors.add(variable.getLabel() + " must be a number.");
            }
        }
        return values;
    }

    private LocalTime parseTime(PolicyTestForm form, List<String> errors) {
        String text = InputParser.clean(form.getTime());
        if (text.isEmpty()) {
            return null;
        }
        try {
            return LocalTime.parse(text);
        } catch (DateTimeParseException e) {
            errors.add("Time must look like 23:00.");
            return null;
        }
    }

    private PolicyCategory parseCategory(String name) {
        try {
            return PolicyCategory.valueOf(InputParser.clean(name));
        } catch (IllegalArgumentException e) {
            return null;
        }
    }
}