
public class UserInfo {
	private String name;
    private String userID;

    public UserInfo(String fullName) {
        this.name = fullName;
        generateUserID();
    }

    private void generateUserID() {
        if (name.contains(" ")) {
            String[] parts = name.split(" ");
            this.userID = parts[0].substring(0,1).toUpperCase() + parts[parts.length-1];
        } else {
            this.userID = "guest";
        }
    }

    public String getName() {
        return name;
    }

    public String getUserID() {
        return userID;
    }
}
