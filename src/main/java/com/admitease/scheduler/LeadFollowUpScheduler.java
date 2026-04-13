package com.admitease.scheduler;

import com.admitease.enums.LeadStatus;
import com.admitease.model.Lead;
import com.admitease.repository.LeadRepository;
import com.admitease.service.WhatsAppService;
import com.admitease.util.MessageTemplates;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class LeadFollowUpScheduler {

    private final LeadRepository leadRepository;
    private final WhatsAppService whatsAppService;

    // Run every day at 10 AM
    @Scheduled(cron = "0 0 10 * * *")
    public void followUpColdLeads() {
        log.info("Running cold lead follow-up job");
        LocalDateTime threeDaysAgo = LocalDateTime.now().minusDays(3);
        
        List<LeadStatus> activeStatuses = List.of(LeadStatus.NEW, LeadStatus.ENGAGED, LeadStatus.INTERESTED);
        List<Lead> leadsToFollowUp = leadRepository.findByStatusInAndLastContactedBefore(activeStatuses, threeDaysAgo);
        
        for (Lead lead : leadsToFollowUp) {
            String msg = MessageTemplates.FOLLOW_UP
                    .replace("{parentName}", lead.getParentName())
                    .replace("{schoolName}", lead.getSchool().getName());
                    
            whatsAppService.sendTextMessage(lead.getPhone(), msg);
            
            lead.setLastContacted(LocalDateTime.now());
            leadRepository.save(lead);
        }
    }
}
