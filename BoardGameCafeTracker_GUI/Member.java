import java.io.Serializable;
import java.util.ArrayList;

public abstract class Member implements Serializable {
    private int id;
    private String name;
    private String phone;
    private ArrayList<Rental> rentals;

    public Member(int id, String name, String phone) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.rentals = new ArrayList<>();
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getPhone() { return phone; }
    public ArrayList<Rental> getRentals() { return rentals; }

    public void addRental(Rental rental) {
        rentals.add(rental);
    }

    public abstract String getMemberType();
    public abstract double getLateFeePerDay();

    public void displayInfo() {
        System.out.println("Member ID: " + id + " | Name: " + name
                + " | Phone: " + phone + " | Type: " + getMemberType());
    }
}
