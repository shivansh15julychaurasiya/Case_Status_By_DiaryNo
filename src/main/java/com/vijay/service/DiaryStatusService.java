package com.vijay.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import com.vijay.entity.DiaryStatusResponse;
import com.vijay.repository.DiaryRepository;

@Service
public class DiaryStatusService {

    @Autowired
    private DiaryRepository repository1;

    public DiaryStatusResponse getDiaryStatus(String diaryNo) {
    	
    	/*        ###############################################  Vijay Chaurasiya   ######################################################## */

        DiaryStatusResponse response = new DiaryStatusResponse();
        

        //  Try Registered Case
        if (repository1.existsInRegisteredCase(diaryNo)) {

        	
            response.setType("CASE");
            response.setStages(repository1.getCaseStages(diaryNo));
            response.setDefects(repository1.getCaseDefects(diaryNo));
            response.setCaseDetails(repository1.getCaseDetails(diaryNo));

            return response;
        }

        //  Try Application
        if (repository1.existsInApplication(diaryNo)) {

            response.setType("APPLICATION");
            
            response.setStages(repository1.getApplicationStages(diaryNo));
            response.setDefects(repository1.getApplicationDefects(diaryNo));
            response.setApplicationDetails(repository1.getApplicationDetails(diaryNo));

            return response;
        }

        //  Try Caveat
		
		 if (repository1.existsInCaveat(diaryNo)) {
		 
		  response.setType("CAVEAT"); 
		  response.setStages(repository1.getCaveatStages(diaryNo));
		  response.setDefects(repository1.getcaveatdefect(diaryNo));
		  
		  
		 return response; }
		 
        //  Not Found
		 response.setType("Record Not Found"); 
        return response;
    }
    
}
