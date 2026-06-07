package dao;

import model.Organization;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;

public class OrganizationDAO {

    public boolean addOrganization(Organization org) {

        String sql = "INSERT INTO Organization "
                   + "(name, type, contact_info) "
                   + "VALUES (?, ?, ?)";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, org.getName());
            ps.setString(2, org.getType());
            ps.setString(3, org.getContactInfo());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public ArrayList<Organization> getAllOrganizations() {

        ArrayList<Organization> list = new ArrayList<>();

        String sql = "SELECT * FROM Organization";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {

                Organization org = new Organization();

                org.setOrgId(rs.getInt("org_id"));
                org.setName(rs.getString("name"));
                org.setType(rs.getString("type"));
                org.setContactInfo(rs.getString("contact_info"));

                list.add(org);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean updateOrganization(Organization org) {

        String sql = "UPDATE Organization SET "
                   + "name = ?, type = ?, contact_info = ? "
                   + "WHERE org_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, org.getName());
            ps.setString(2, org.getType());
            ps.setString(3, org.getContactInfo());
            ps.setInt(4, org.getOrgId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteOrganization(int orgId) {

        String sql = "DELETE FROM Organization WHERE org_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, orgId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}