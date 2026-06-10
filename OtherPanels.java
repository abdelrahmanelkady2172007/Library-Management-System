public class User {
    private String id, name, email, hashedPassword, role;

    public User(String id, String name, String email, String hashedPassword, String role) {
        this.id = id;
        this.name = name;
        this.email = email;
        this.hashedPassword = hashedPassword;
        this.role = role;
    }

    public String getUserId()         { return id; }
    public String getName()           { return name; }
    public String getEmail()          { return email; }
    public String getHashedPassword() { return hashedPassword; }
    public String getRole()           { return role; }

    // Simple hash - better than plain text, appropriate for a student project
    public static String hashPassword(String password) {
        int hash = 17;
        for (char c : password.toCharArray()) {
            hash = hash * 31 + c;
        }
        return Integer.toHexString(hash);
    }

    public boolean checkPassword(String plainPassword) {
        return hashedPassword.equals(hashPassword(plainPassword));
    }

    public String toCSV() {
        return String.join(",", id, escape(name), escape(email), hashedPassword, role);
    }

    public static User fromCSV(String line) {
        String[] p = line.split(",", 5);
        return new User(p[0], unescape(p[1]), unescape(p[2]), p[3], p[4]);
    }

    private static String escape(String s) {
        if (s.contains(",") || s.contains("\"")) return "\"" + s.replace("\"", "\"\"") + "\"";
        return s;
    }

    private static String unescape(String s) {
        if (s.startsWith("\"") && s.endsWith("\"")) {
            s = s.substring(1, s.length() - 1).replace("\"\"", "\"");
        }
        return s;
    }
}
