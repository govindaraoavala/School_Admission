package com.admitease.service;

import com.admitease.dto.CampaignRequest;
import com.admitease.dto.CampaignResponse;
import com.admitease.enums.CampaignStatus;
import com.admitease.exception.ResourceNotFoundException;
import com.admitease.model.Campaign;
import com.admitease.model.Lead;
import com.admitease.model.School;
import com.admitease.repository.CampaignRepository;
import com.admitease.repository.LeadRepository;
import com.admitease.repository.SchoolRepository;
import lombok.RequiredArgsConstructor;
import org.modelmapper.ModelMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CampaignService {

    private final CampaignRepository campaignRepository;
    private final SchoolRepository schoolRepository;
    private final LeadRepository leadRepository;
    private final WhatsAppService whatsAppService;
    private final ModelMapper modelMapper;

    public CampaignResponse createCampaign(UUID schoolId, CampaignRequest request) {
        School school = schoolRepository.findById(schoolId)
                .orElseThrow(() -> new ResourceNotFoundException("School", "id", schoolId));

        Campaign campaign = Campaign.builder()
                .school(school)
                .name(request.getName())
                .messageTemplate(request.getMessageTemplate())
                .language(request.getLanguage() != null ? request.getLanguage() : "en")
                .targetPincodes(request.getTargetPincodes())
                .waTemplateName(request.getWaTemplateName())
                .status(CampaignStatus.DRAFT)
                .totalLeads(0)
                .totalSent(0)
                .totalDelivered(0)
                .totalRead(0)
                .totalResponded(0)
                .totalConverted(0)
                .build();
                
        campaign = campaignRepository.save(campaign);
        return mapToResponse(campaign);
    }

    public CampaignResponse launchCampaign(UUID campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));

        campaign.setStatus(CampaignStatus.RUNNING);
        campaign.setStartedAt(LocalDateTime.now());
        
        List<Lead> leads = leadRepository.findBySchoolId(campaign.getSchool().getId());
        campaign.setTotalLeads(leads.size());
        
        campaign = campaignRepository.save(campaign);
        
        whatsAppService.sendBulkMessages(leads, campaign);
        
        return mapToResponse(campaign);
    }

    public List<CampaignResponse> getCampaigns(UUID schoolId) {
        return campaignRepository.findBySchoolIdOrderByCreatedAtDesc(schoolId)
                .stream().map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public CampaignResponse getCampaignStats(UUID campaignId) {
        Campaign campaign = campaignRepository.findById(campaignId)
                .orElseThrow(() -> new ResourceNotFoundException("Campaign", "id", campaignId));
        return mapToResponse(campaign);
    }
    
    private CampaignResponse mapToResponse(Campaign campaign) {
        CampaignResponse response = modelMapper.map(campaign, CampaignResponse.class);
        if (campaign.getTotalLeads() > 0) {
            response.setConversionRate((double) campaign.getTotalConverted() / campaign.getTotalLeads() * 100);
        } else {
            response.setConversionRate(0.0);
        }
        return response;
    }
}
