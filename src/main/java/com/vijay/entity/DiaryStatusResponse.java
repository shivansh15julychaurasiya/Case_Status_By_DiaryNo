package com.vijay.entity;

import java.util.List;

import com.vijay.dto.ApplicationDetailsDTO;
import com.vijay.dto.CaseDetailsDTO;
import com.vijay.dto.DefectDTO;
import com.vijay.dto.StageDTO;

public class DiaryStatusResponse {
	
	
	/*        ###############################################  Vijay Chaurasiya   ######################################################## */

	

    private List<StageDTO> stages;
    private List<DefectDTO> defects;
    private CaseDetailsDTO caseDetails;
    private ApplicationDetailsDTO applicationDetails;
    public ApplicationDetailsDTO getApplicationDetails() {
		return applicationDetails;
	}
	public void setApplicationDetails(ApplicationDetailsDTO applicationDetails) {
		this.applicationDetails = applicationDetails;
	}
	private String type;
    
    
    
	public List<StageDTO> getStages() {
		return stages;
	}
	public void setStages(List<StageDTO> stages) {
		this.stages = stages;
	}
	public List<DefectDTO> getDefects() {
		return defects;
	}
	public void setDefects(List<DefectDTO> defects) {
		this.defects = defects;
	}
	public CaseDetailsDTO getCaseDetails() {
		return caseDetails;
	}
	public void setCaseDetails(CaseDetailsDTO caseDetails) {
		this.caseDetails = caseDetails;
	}
	public String getType() {
		return type;
	}
	public void setType(String type) {
		this.type = type;
	}

    // getters & setters
    
}


