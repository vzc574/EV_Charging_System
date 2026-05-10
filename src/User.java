public class User {
    private int userId;
    private String name;
    private String carModel;
    private String chargerType;

    // Constructor
    public User(int userId, String name, String carModel, String chargerType) {
        this.userId = userId;
        this.name = name;
        this.carModel = carModel;
        this.chargerType = chargerType;
    }

    // Getters
    public int getUserId() { return userId; }
    public String getName() { return name; }
    public String getCarModel() { return carModel; }
    public String getChargerType() { return chargerType; }

    // Setters
    public void setUserId(int userId) { this.userId = userId; }
    public void setName(String name) { this.name = name; }
    public void setCarModel(String carModel) { this.carModel = carModel; }
    public void setChargerType(String chargerType) { this.chargerType = chargerType; }
} 