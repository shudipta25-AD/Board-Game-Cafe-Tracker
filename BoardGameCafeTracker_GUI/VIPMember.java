import java.io.Serializable;
public class VIPMember extends Member {
    public VIPMember(int id, String name, String phone) {
        super(id, name, phone);
    }

    @Override
    public String getMemberType() {
        return "VIP";
    }

    @Override
    public double getLateFeePerDay() {
        return 10.0;
    }
}
