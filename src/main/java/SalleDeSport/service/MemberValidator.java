package SalleDeSport.service;

public class MemberValidator implements Validator<Member> {

    private static final Pattern NAME = Pattern.compile("^\\p{L}[\\p{L} '\\-]{0,49}$");
    private static final Pattern EMAIL = Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9]{8,15}$");

    @Override
    public List<String> validate(Member member) {
        List<String> errors = new ArrayList<>();
        validateName(member.getFirstName(), "First name", errors);
        validateName(member.getLastName(), "Last name", errors);

        if (isBlank(member.getEmail())) {
            errors.add("Email is required.");
        } else if (!EMAIL.matcher(member.getEmail()).matches()) {
            errors.add("Email format is invalid (example: name@domain.com).");
        }

        if (isBlank(member.getPhone())) {
            errors.add("Phone is required.");
        } else if (!PHONE.matcher(member.getPhone()).matches()) {
            errors.add("Phone must contain 8 to 15 digits, optionally starting with +.");
        }

        if (member.getMembershipType() == null) {
            errors.add("Membership type is required.");
        }
        if (member.getStatus() == null) {
            errors.add("Status is required.");
        }
        if (member.getRegistrationDate() == null) {
            errors.add("Registration date is required.");
        }
        return errors;
    }

    private static void validateName(String value, String field, List<String> errors) {
        if (isBlank(value)) {
            errors.add(field + " is required.");
        } else if (!NAME.matcher(value).matches()) {
            errors.add(field + " must contain only letters, spaces, ' or - (max 50 characters).");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.isBlank();
    }
}

