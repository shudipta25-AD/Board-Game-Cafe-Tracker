import java.io.Serializable;
public class RegularMember extends Member {
    public RegularMember(int id, String name, String phone) {
        super(id, name, phone);
    }

    @Override
    public String getMemberType() {
        return "Regular";
    }

    @Override
    public double getLateFeePerDay() {
        return 20.0;
    }
}
