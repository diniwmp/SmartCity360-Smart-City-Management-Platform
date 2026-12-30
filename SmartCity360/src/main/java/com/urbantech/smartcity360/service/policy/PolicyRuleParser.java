package com.urbantech.smartcity360.service.policy;

import com.urbantech.smartcity360.exception.PolicyParseException;
import com.urbantech.smartcity360.util.AppConstants;

import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;


public class PolicyRuleParser {

    private static final Pattern TIME_PATTERN = Pattern.compile("^(\\d{1,2}):(\\d{2})$");
    private static final String OPERATOR_CHARS = "<>=!";
    private static final String KEYWORD_AND = "AND";
    private static final String KEYWORD_OR = "OR";
    private static final String KEYWORD_NOT = "NOT";
    private static final String KEYWORD_TIME = "TIME";
    private static final String KEYWORD_BETWEEN = "BETWEEN";

    private enum TokenType { NUMBER, TIME, WORD, OPERATOR, OPEN, CLOSE, END }

    private record Token(TokenType type, String text, int position) { }

    public PolicyExpression parse(String ruleText) throws PolicyParseException {
        if (ruleText == null || ruleText.isBlank()) {
            throw new PolicyParseException("The rule is empty.");
        }
        if (ruleText.length() > AppConstants.POLICY_RULE_MAX_LENGTH) {
            throw new PolicyParseException("The rule is too long (maximum "
                    + AppConstants.POLICY_RULE_MAX_LENGTH + " characters).");
        }
        return new ParseRun(tokenize(ruleText)).parseRule();
    }



    private List<Token> tokenize(String text) throws PolicyParseException {
        List<Token> tokens = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (Character.isWhitespace(c)) {
                i++;
            } else if (c == '(') {
                tokens.add(new Token(TokenType.OPEN, "(", i++));
            } else if (c == ')') {
                tokens.add(new Token(TokenType.CLOSE, ")", i++));
            } else if (OPERATOR_CHARS.indexOf(c) >= 0) {
                i = readOperator(text, i, tokens);
            } else if (startsNumber(text, i)) {
                i = readNumberOrTime(text, i, tokens);
            } else if (Character.isLetter(c) || c == '_') {
                i = readWord(text, i, tokens);
            } else {
                throw new PolicyParseException("Unexpected character '" + c + "'.", i);
            }
        }
        tokens.add(new Token(TokenType.END, "", text.length()));
        return tokens;
    }

    private int readOperator(String text, int start, List<Token> tokens) throws PolicyParseException {
        int end = start + 1;
        if (end < text.length() && text.charAt(end) == '=') {
            end++;
        }
        String symbol = text.substring(start, end);
        if (ComparisonOperator.fromSymbol(symbol).isEmpty()) {
            throw new PolicyParseException("Unknown operator '" + symbol + "'. Use >, >=, <, <=, = or !=.", start);
        }
        tokens.add(new Token(TokenType.OPERATOR, symbol, start));
        return end;
    }

    private boolean startsNumber(String text, int i) {
        char c = text.charAt(i);
        return Character.isDigit(c) || (c == '-' && i + 1 < text.length() && Character.isDigit(text.charAt(i + 1)));
    }

    private int readNumberOrTime(String text, int start, List<Token> tokens) {
        int i = start;
        if (text.charAt(i) == '-') {
            i++;
        }
        i = skipDigits(text, i);
        TokenType type = TokenType.NUMBER;
        if (i < text.length() && text.charAt(i) == ':') {
            type = TokenType.TIME;
            i = skipDigits(text, i + 1);
        } else if (i < text.length() && text.charAt(i) == '.') {
            i = skipDigits(text, i + 1);
        }
        tokens.add(new Token(type, text.substring(start, i), start));
        return i;
    }

    private int readWord(String text, int start, List<Token> tokens) {
        int i = start;
        while (i < text.length() && (Character.isLetterOrDigit(text.charAt(i)) || text.charAt(i) == '_')) {
            i++;
        }
        tokens.add(new Token(TokenType.WORD, text.substring(start, i).toUpperCase(Locale.ROOT), start));
        return i;
    }

    private int skipDigits(String text, int from) {
        int i = from;
        while (i < text.length() && Character.isDigit(text.charAt(i))) {
            i++;
        }
        return i;
    }


    private static final class ParseRun {

        private final List<Token> tokens;
        private int index;
        private int depth;

        ParseRun(List<Token> tokens) {
            this.tokens = tokens;
        }

        PolicyExpression parseRule() throws PolicyParseException {
            PolicyExpression rule = parseOr();
            Token next = peek();
            if (next.type() != TokenType.END) {
                throw error("Unexpected '" + next.text() + "'. Expected AND, OR or the end of the rule.", next);
            }
            return rule;
        }

        private PolicyExpression parseOr() throws PolicyParseException {
            PolicyExpression left = parseAnd();
            while (isWord(KEYWORD_OR)) {
                advance();
                left = new OrLogicExpression(left, parseAnd());
            }
            return left;
        }

        private PolicyExpression parseAnd() throws PolicyParseException {
            PolicyExpression left = parseNot();
            while (isWord(KEYWORD_AND)) {
                advance();
                left = new AndLogicExpression(left, parseNot());
            }
            return left;
        }

        private PolicyExpression parseNot() throws PolicyParseException {
            if (isWord(KEYWORD_NOT)) {
                advance();
                enter();
                PolicyExpression operand = parseNot();
                leave();
                return new NotLogicExpression(operand);
            }
            return parsePrimary();
        }

        private PolicyExpression parsePrimary() throws PolicyParseException {
            Token token = peek();
            if (token.type() == TokenType.OPEN) {
                enter();
                advance();
                PolicyExpression inner = parseOr();
                expect(TokenType.CLOSE, "Expected ')' to close the bracket.");
                leave();
                return inner;
            }
            if (token.type() == TokenType.WORD) {
                return KEYWORD_TIME.equals(token.text()) ? parseTimeRange() : parseComparison();
            }
            throw error("Expected a condition such as NOISE > 70.", token);
        }

        private PolicyExpression parseComparison() throws PolicyParseException {
            Token name = advance();
            PolicyVariable variable = PolicyVariable.fromName(name.text()).orElse(null);
            if (variable == null) {
                throw error("Unknown name '" + name.text() + "'. You can use: " + PolicyVariable.namesList() + ", TIME.", name);
            }

            Token operatorToken = advance();
            if (operatorToken.type() != TokenType.OPERATOR) {
                throw error("Expected a comparison (>, >=, <, <=, = or !=) after " + name.text() + ".", operatorToken);
            }
            ComparisonOperator operator = ComparisonOperator.fromSymbol(operatorToken.text())
                    .orElseThrow(IllegalStateException::new);

            Token number = advance();
            if (number.type() != TokenType.NUMBER) {
                throw error("Expected a number after '" + name.text() + " " + operatorToken.text() + "'.", number);
            }
            return new ComparisonExpression(variable, operator, Double.parseDouble(number.text()));
        }

        private PolicyExpression parseTimeRange() throws PolicyParseException {
            advance();
            Token between = advance();
            if (between.type() != TokenType.WORD || !KEYWORD_BETWEEN.equals(between.text())) {
                throw error("Expected BETWEEN after TIME, for example TIME BETWEEN 22:00 AND 06:00.", between);
            }
            LocalTime start = parseTime(expectTime("Expected a start time such as 22:00."));
            Token and = advance();
            if (and.type() != TokenType.WORD || !KEYWORD_AND.equals(and.text())) {
                throw error("Expected AND between the two times.", and);
            }
            LocalTime end = parseTime(expectTime("Expected an end time such as 06:00."));
            return new TimeRangeExpression(start, end);
        }

        private Token expectTime(String message) throws PolicyParseException {
            Token token = advance();
            if (token.type() != TokenType.TIME) {
                throw error(message, token);
            }
            return token;
        }

        private LocalTime parseTime(Token token) throws PolicyParseException {
            Matcher matcher = TIME_PATTERN.matcher(token.text());
            if (matcher.matches()) {
                int hours = Integer.parseInt(matcher.group(1));
                int minutes = Integer.parseInt(matcher.group(2));
                if (hours <= 23 && minutes <= 59) {
                    return LocalTime.of(hours, minutes);
                }
            }
            throw error("'" + token.text() + "' is not a valid time. Use HH:mm, for example 22:00.", token);
        }


        private Token peek() {
            return tokens.get(index);
        }

        private Token advance() {
            Token token = tokens.get(index);
            if (token.type() != TokenType.END) {
                index++;
            }
            return token;
        }

        private boolean isWord(String keyword) {
            Token token = peek();
            return token.type() == TokenType.WORD && keyword.equals(token.text());
        }

        private void expect(TokenType type, String message) throws PolicyParseException {
            Token token = advance();
            if (token.type() != type) {
                throw error(message, token);
            }
        }

        private void enter() throws PolicyParseException {
            if (++depth > AppConstants.POLICY_MAX_NESTING) {
                throw error("The rule is nested too deeply.", peek());
            }
        }

        private void leave() {
            depth--;
        }

        private PolicyParseException error(String message, Token token) {
            return new PolicyParseException(message, token.position());
        }
    }
}