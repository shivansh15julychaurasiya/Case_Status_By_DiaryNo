package com.vijay.repository;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.vijay.dto.ApplicationDetailsDTO;
import com.vijay.dto.CaseDetailsDTO;
import com.vijay.dto.DefectDTO;
import com.vijay.dto.StageDTO;

@Repository
public class DiaryRepository {
	
	
	
	/*        ###############################################  Vijay Chaurasiya   ######################################################## */


    @Autowired
    private JdbcTemplate jdbcTemplate;

    public boolean existsInRegisteredCase(String diaryNo) {
        String sql = "select count(*) from registered_case_details where rcd_diary_no = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, diaryNo);
        return count != null && count > 0;
    }

    public boolean existsInApplication(String diaryNo) {
        String sql = "select count(*) from application where ap_diary_no = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, diaryNo);
        return count != null && count > 0;
    }

    public boolean existsInCaveat(String diaryNo) {
        String sql = "select count(*) from caveat where cav_diary_no = ?";
        Integer count = jdbcTemplate.queryForObject(sql, Integer.class, diaryNo);
        return count != null && count > 0;
    }
    
    
    
    ///   get case stage from registered case details
    public List<StageDTO> getCaseStages(String diaryNo) {

    	String sql =
    	        "select rcs_cr_date, " +
    	        "       (select lk_longname from lookup where lk_id = rcs_stage_lid) as stage_name " +
    	        "from registered_case_stages " +
    	        "where rcs_stage_lid != 1000049 " +
    	        "and rcs_rcd_mid IN ( " +
    	        "    select rcd_id " +
    	        "    from registered_case_details " +
    	        "    where rcd_diary_no = ? " +
    	        ") " +
    	        "order by rcs_cr_date asc";


        return jdbcTemplate.query(sql, new Object[]{diaryNo},
                (rs, rowNum) -> {
                    StageDTO dto = new StageDTO();
                    dto.setStageId(rowNum+1);
                    dto.setStageName(rs.getString("stage_name"));
                    dto.setStageDate(rs.getString("rcs_cr_date"));
                    return dto;
                });
    }

    
    
    // get defects from registered case details table
    public List<DefectDTO> getCaseDefects(String diaryNo) {

    	String sql =
    	        "select (select name from checklist where c_id = cm_checklist_id) as defect, " +
    	        "       cm_remark " +
    	        "from case_checklist_mapping " +
    	        "where cm_rec_status = 1 " +
    	        "and cm_rcd_mid IN ( " +
    	        "    select rcd_id " +
    	        "    from registered_case_details " +
    	        "    where rcd_stage_lid = 1000041 " +
    	        "    and rcd_diary_no = ? " +
    	        ")";


        return jdbcTemplate.query(sql, new Object[]{diaryNo},
                (rs, rowNum) -> {
                    DefectDTO dto = new DefectDTO();
                    dto.setDefect(rs.getString("defect"));
                    dto.setRemark(rs.getString("cm_remark"));
                    return dto;
                });
    }


    // get casefile details
    public CaseDetailsDTO getCaseDetails(String diaryNo) {

    	String sql =
    	        "select (select ct_label from case_types where ct_id = rcd_ct_id) as case_type, " +
    	        "       rcd_case_no, " +
    	        "       rcd_case_year " +
    	        "from registered_case_details " +
    	        "where rcd_stage_lid = 1000049 " +
    	        "and rcd_diary_no = ?";


        return jdbcTemplate.query(sql, new Object[]{diaryNo}, rs -> {
            if (rs.next()) {
                CaseDetailsDTO dto = new CaseDetailsDTO();
                dto.setCaseType(rs.getString("case_type"));
                dto.setCaseNo(rs.getString("rcd_case_no"));
                dto.setCaseYear(rs.getString("rcd_case_year"));
                return dto;
            }
            return null;
        });
    }
    
	/*        ###############################################  Vijay Chaurasiya   ######################################################## */

    
    // get application stages
    public List<StageDTO> getApplicationStages(String diaryNo) {

        String sql =
            "SELECT aps.as_cr_date, " +
            "       (SELECT lk.lk_longname " +
            "        FROM lookup lk " +
            "        WHERE lk.lk_id = aps.as_stage_lid) AS stage_name, " +
            "       aps.as_stage_lid " +
            "FROM application_stage aps " +
            "WHERE aps.as_stage_lid <> 1000049 " +
            "AND aps.as_ap_mid IN ( " +
            "    SELECT ap.ap_id " +
            "    FROM application ap " +
            "    WHERE ap.ap_diary_no = ? " +
            ") " +
            "ORDER BY aps.as_cr_date ASC";

        return jdbcTemplate.query(
            sql,
            new Object[]{diaryNo},
            (rs, rowNum) -> {
                StageDTO dto = new StageDTO();

                dto.setStageDate(rs.getTimestamp("as_cr_date").toString());
                dto.setStageName(rs.getString("stage_name"));
                dto.setStageId(rs.getLong("as_stage_lid")); // optional

                return dto;
            }
        );
    }
    
    
  /// get application defects
    public List<DefectDTO> getApplicationDefects(String diaryNo) {

        String sql =
            "SELECT cl.name AS defect, " +
            "       acm.cm_remark AS remark " +
            "FROM application_checklist_mapping acm " +
            "JOIN application ap ON ap.ap_id = acm.cm_ap_mid " +
            "LEFT JOIN checklist cl ON cl.c_id = acm.cm_checklist_id " +
            "WHERE acm.cm_rec_status = 1 " +
            "AND ap.ap_stage_lid = 1000041 " +
            "AND ap.ap_diary_no = ?";

        return jdbcTemplate.query(
            sql,
            new Object[]{diaryNo},
            (rs, rowNum) -> {
                DefectDTO dto = new DefectDTO();

                dto.setDefect(rs.getString("defect"));
                dto.setRemark(rs.getString("remark"));

                return dto;
            }
        );
    }


    
    // get application details:
    public ApplicationDetailsDTO getApplicationDetails(String diaryNo) {

        String sql =
            "SELECT " +
            "    (SELECT at.at_name " +
            "     FROM application_types at " +
            "     WHERE at.at_id = ap.ap_at_mid) AS application_type, " +
            "    ap.ap_no, " +
            "    ap.ap_year " +
            "FROM application ap " +
            "WHERE ap.ap_stage_lid = 1000049 " +
            "AND ap.ap_diary_no = ?";

        return jdbcTemplate.query(
            sql,
            new Object[]{diaryNo},
            rs -> {
                if (rs.next()) {
                    ApplicationDetailsDTO dto = new ApplicationDetailsDTO();

                    dto.setApplicationType(rs.getString("application_type"));
                    dto.setApplicationNo(rs.getString("ap_no"));
                    dto.setApplicationYear(rs.getString("ap_year"));

                    return dto;
                }
                return null;
            }
        );
    }

    
    
    /// get caveat stages
    public List<StageDTO> getCaveatStages(String diaryNo) {

        String sql =
            "SELECT cs.cs_cr_date, " +
            "       (SELECT lk.lk_longname " +
            "        FROM lookup lk " +
            "        WHERE lk.lk_id = cs.cs_stage_lid) AS stage_name, " +
            "       cs.cs_stage_lid " +
            "FROM caveat_stage cs " +
            "WHERE cs.cs_stage_lid <> 1000049 " +
            "AND cs.cs_cav_mid IN ( " +
            "    SELECT cav.cav_id " +
            "    FROM caveat cav " +
            "    WHERE cav.cav_diary_no = ? " +
            ") " +
            "ORDER BY cs.cs_cr_date ASC";

        return jdbcTemplate.query(
            sql,
            new Object[]{diaryNo},
            (rs, rowNum) -> {
                StageDTO dto = new StageDTO();

                dto.setStageDate(rs.getTimestamp("cs_cr_date").toString());
                dto.setStageName(rs.getString("stage_name"));
                dto.setStageId(rs.getLong("cs_stage_lid"));

                return dto;
            }
        );
    }
    
    
  /// get caveat defects
    public List<DefectDTO> getcaveatdefect(String diaryNo) {

        String sql =
            "SELECT cl.name AS defect, " +
            "       ccm.cm_remark AS remark " +
            "FROM caveat_checklist_mapping ccm " +
            "JOIN caveat cav ON cav.cav_id = ccm.cm_cav_mid " +
            "LEFT JOIN checklist cl ON cl.c_id = ccm.cm_checklist_id " +
            "WHERE ccm.cm_rec_status = 1 " +
            "AND cav.cav_stage_lid = 1000041 " +
            "AND cav.cav_diary_no = ?";

        return jdbcTemplate.query(
            sql,
            new Object[]{diaryNo},
            (rs, rowNum) -> {
                DefectDTO dto = new DefectDTO();

                dto.setDefect(rs.getString("defect"));
                dto.setRemark(rs.getString("remark"));

                return dto;
            }
        );
    }

    
	/*        ###############################################  Vijay Chaurasiya   ######################################################## */




}
