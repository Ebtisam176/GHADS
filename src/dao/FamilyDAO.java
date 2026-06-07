package dao;

import model.Family;
import java.sql.*;
import java.util.ArrayList;

public class FamilyDAO {

    public ArrayList<Family> getAllFamilies() {
        ArrayList<Family> list = new ArrayList<>();
        String sql = "SELECT * FROM Family";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                Family f = new Family();
                f.setFamilyId(rs.getInt("family_id"));
                f.setHouseholdName(rs.getString("household_name"));
                f.setPhone(rs.getString("phone"));
                f.setLocation(rs.getString("location"));
                f.setFamilySize(rs.getInt("family_size"));
                f.setNationalId(rs.getString("national_id"));
                f.setVulnerabilityLevel(rs.getString("vulnerability_level"));
                f.setRegistrationDate(rs.getDate("registration_date").toLocalDate());

                Date lastAid = rs.getDate("last_aid_date");
                if (lastAid != null) {
                    f.setLastAidDate(lastAid.toLocalDate());
                }

                list.add(f);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean addFamily(Family f) {
        String sql = "INSERT INTO Family "
                + "(household_name, phone, location, family_size, national_id, vulnerability_level, registration_date, last_aid_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, f.getHouseholdName());
            ps.setString(2, f.getPhone());
            ps.setString(3, f.getLocation());
            ps.setInt(4, f.getFamilySize());
            ps.setString(5, f.getNationalId());
            ps.setString(6, f.getVulnerabilityLevel());
            ps.setDate(7, Date.valueOf(f.getRegistrationDate()));

            if (f.getLastAidDate() != null) {
                ps.setDate(8, Date.valueOf(f.getLastAidDate()));
            } else {
                ps.setNull(8, Types.DATE);
            }

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean updateFamily(Family f) {
        String sql = "UPDATE Family SET household_name=?, phone=?, location=?, family_size=?, "
                + "national_id=?, vulnerability_level=?, registration_date=?, last_aid_date=? "
                + "WHERE family_id=?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, f.getHouseholdName());
            ps.setString(2, f.getPhone());
            ps.setString(3, f.getLocation());
            ps.setInt(4, f.getFamilySize());
            ps.setString(5, f.getNationalId());
            ps.setString(6, f.getVulnerabilityLevel());
            ps.setDate(7, Date.valueOf(f.getRegistrationDate()));

            if (f.getLastAidDate() != null) {
                ps.setDate(8, Date.valueOf(f.getLastAidDate()));
            } else {
                ps.setNull(8, Types.DATE);
            }

            ps.setInt(9, f.getFamilyId());

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteFamily(int familyId) {
        String sql = "DELETE FROM Family WHERE family_id=?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, familyId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean isNationalIdExists(String nationalId) {
        String sql = "SELECT family_id FROM Family WHERE national_id=?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setString(1, nationalId);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}