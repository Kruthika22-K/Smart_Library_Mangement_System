import java.util.ArrayList;
import java.util.List;

public class MemberService {
    private List<Member> members = new ArrayList<>();

    // 1. Register new student
    public boolean registerMember(Member member) {
        if (findById(member.getId()) != null) {
            System.out.println("A member with ID " + member.getId() + " already exists.");
            return false;
        }
        members.add(member);
        System.out.println("Member registered successfully.");
        return true;
    }

    // 2. Delete member account
    public boolean deleteMember(int id) {
        Member m = findById(id);
        if (m == null) {
            System.out.println("Member not found with ID " + id);
            return false;
        }
        members.remove(m);
        System.out.println("Member deleted successfully.");
        return true;
    }

    // 3. Update member details (null or blank keeps the old value)
    public boolean updateMember(int id, String newName, String newEmail, String newPhone) {
        Member m = findById(id);
        if (m == null) {
            System.out.println("Member not found with ID " + id);
            return false;
        }
        if (newName != null && !newName.trim().isEmpty()) m.setName(newName.trim());
        if (newEmail != null && !newEmail.trim().isEmpty()) m.setEmail(newEmail.trim());
        if (newPhone != null && !newPhone.trim().isEmpty()) m.setPhone(newPhone.trim());
        System.out.println("Member updated successfully.");
        return true;
    }

    // 6. Maintain contact details
    public boolean updateContactDetails(int id, String newEmail, String newPhone) {
        return updateMember(id, null, newEmail, newPhone);
    }

    // 4. Display all registered members
    public void displayAllMembers() {
        System.out.println("\n--- Registered Members ---");
        if (members.isEmpty()) {
            System.out.println("No members registered.");
            return;
        }
        for (Member m : members) System.out.println(m);
    }

    // 5. Search member by ID
    public Member searchById(int id) {
        return findById(id);
    }

    public Member getMember(int id) {
        return findById(id);
    }

    public List<Member> getAllMembers() {
        return members;
    }

    private Member findById(int id) {
        for (Member m : members) {
            if (m.getId() == id) return m;
        }
        return null;
    }
}