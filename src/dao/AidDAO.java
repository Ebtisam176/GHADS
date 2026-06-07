package dao;

import model.AidDistribution;
import java.sql.*;
import java.util.ArrayList;

public class AidDAO {

    public ArrayList<AidDistribution> getAllAid() {
        ArrayList<AidDistribution> list = new ArrayList<>();

        String sql = "SELECT * FROM AidDistribution";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                AidDistribution a = new AidDistribution();

                a.setDistributionId(rs.getInt("distribution_id"));
                a.setFamilyId(rs.getInt("family_id"));
                a.setOrgId(rs.getInt("org_id"));
                a.setDistributedBy(rs.getInt("distributed_by"));
                a.setAidType(rs.getString("aid_type"));
                a.setDistributionDate(rs.getDate("distribution_date").toLocalDate());

                list.add(a);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return list;
    }

    public boolean addAid(AidDistribution a) {
        String sql = "INSERT INTO AidDistribution "
                + "(family_id, org_id, distributed_by, aid_type, distribution_date) "
                + "VALUES (?, ?, ?, ?, ?)";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, a.getFamilyId());
            ps.setInt(2, a.getOrgId());
            ps.setInt(3, a.getDistributedBy());
            ps.setString(4, a.getAidType());
            ps.setDate(5, Date.valueOf(a.getDistributionDate()));

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean deleteAid(int distributionId) {
        String sql = "DELETE FROM AidDistribution WHERE distribution_id = ?";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, distributionId);

            return ps.executeUpdate() > 0;

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }

    public boolean checkDuplicateWithin30Days(int familyId, String aidType) {
        String sql = "SELECT * FROM AidDistribution "
                + "WHERE family_id = ? "
                + "AND aid_type = ? "
                + "AND distribution_date >= DATE_SUB(CURDATE(), INTERVAL 30 DAY)";

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(sql);

            ps.setInt(1, familyId);
            ps.setString(2, aidType);

            ResultSet rs = ps.executeQuery();
            return rs.next();

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return false;
    }
}