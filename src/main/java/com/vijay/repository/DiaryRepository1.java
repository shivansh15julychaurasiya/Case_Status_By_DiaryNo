package com.vijay.repository;


import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import com.vijay.dto.CaseDetailsDTO;
import com.vijay.dto.DefectDTO;
import com.vijay.dto.StageDTO;

@Repository
public class DiaryRepository1 {

    private final JdbcTemplate jdbcTemplate;

    private final SimpleDateFormat outputFormat =
            new SimpleDateFormat("dd-MM-yyyy HH:mm:ss");

    public DiaryRepository1(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }


    /* ###############################################
       EXISTS CHECKS (Same logic as JSP fallback)
    ################################################ */

    public boolean existsInRegisteredCase(String diaryNo) {

        String sql =
            "select count(*) from registered_case_details where rcd_diary_no = ?";

        Integer count =
            jdbcTemplate.queryForObject(sql, Integer.class, diaryNo);

        return count != null && count > 0;
    }


    public boolean existsInApplication(String diaryNo) {

        String sql =
            "select count(*) from application where ap_diary_no = ?";

        Integer count =
            jdbcTemplate.queryForObject(sql, Integer.class, diaryNo);

        return count != null && count > 0;
    }


    public boolean existsInCaveat(String diaryNo) {

        String sql =
            "select count(*) from caveat where cav_diary_no = ?";

        Integer count =
            jdbcTemplate.queryForObject(sql, Integer.class, diaryNo);

        return count != null && count > 0;
    }



    
    //   CASE STAGES (FIXED WITH RESUBMITTED LOGIC)
   

    public List<StageDTO> getCaseStages(String diaryNo) {

        String sql =
            "select rcs_cr_date, " +
            "       rcs_stage_lid, " +
            "       (select lk_longname from lookup where lk_id = rcs_stage_lid) as stage_name " +
            "from registered_case_stages " +
            "where rcs_stage_lid != 1000049 " +
            "and rcs_rcd_mid IN ( " +
            "    select rcd_id " +
            "    from registered_case_details " +
            "    where rcd_diary_no = ? " +
            ") " +
            "order by rcs_cr_date asc";


        AtomicInteger resubmitCounter = new AtomicInteger(0);


        return jdbcTemplate.query(sql, new Object[]{diaryNo},
                (rs, rowNum) -> {

                    StageDTO dto = new StageDTO();

                    long stageId =
                            rs.getLong("rcs_stage_lid");

                    String stageName =
                            rs.getString("stage_name");

                    // EXACT JSP LOGIC
                    if (stageId == 1000036L) {

                        int count =
                            resubmitCounter.incrementAndGet();

                        if (count > 1) {
                            stageName = "Re-Submitted";
                        }
                    }

                    Timestamp ts =
                        rs.getTimestamp("rcs_cr_date");

                    String formattedDate =
                        outputFormat.format(ts);

                    dto.setStageId(stageId);
                    dto.setStageName(stageName);
                    dto.setStageDate(formattedDate);

                    return dto;
                });
    }



    
     //  CASE DEFECTS 
   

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


        return jdbcTemplate.query(sql,
                new Object[]{diaryNo},
                (rs, rowNum) -> {

                    DefectDTO dto =
                        new DefectDTO();

                    dto.setDefect(
                        rs.getString("defect"));

                    dto.setRemark(
                        rs.getString("cm_remark"));

                    return dto;
                });
    }



  
     //  CASE DETAILS 
    

    public CaseDetailsDTO getCaseDetails(String diaryNo) {

        String sql =
            "select (select ct_label from case_types where ct_id = rcd_ct_id) as case_type, " +
            "       rcd_case_no, " +
            "       rcd_case_year " +
            "from registered_case_details " +
            "where rcd_stage_lid = 1000049 " +
            "and rcd_diary_no = ?";


        List<CaseDetailsDTO> list =
            jdbcTemplate.query(sql,
                new Object[]{diaryNo},
                (rs, rowNum) -> {

                    CaseDetailsDTO dto =
                        new CaseDetailsDTO();

                    dto.setCaseType(
                        rs.getString("case_type"));

                    dto.setCaseNo(
                        rs.getString("rcd_case_no"));

                    dto.setCaseYear(
                        rs.getString("rcd_case_year"));

                    return dto;
                });


        return list.isEmpty() ? null : list.get(0);
    }
    
    
  

}

