package com.fitness.AiService.service;

import com.fitness.AiService.model.Activity;
import com.fitness.AiService.model.Recommendation;
import com.fitness.AiService.repository.RecommendationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;

import org.springframework.stereotype.Service;

@Service
@Slf4j
@RequiredArgsConstructor

public class ActivityMessageListener {

    private final ActivityAIService aiService;
    private final RecommendationRepository recommendationRepository;

     @RabbitListener(queues= "activity.queue")
    public void processActivity(Activity activity){
         log.info("ran here");
           log.info("Recieved activity for processing : {} ",activity.getId());
           log.info("Generated recommendations : {} ",aiService.generateRecommendation(activity));
         Recommendation recommendation =aiService.generateRecommendation(activity);
         recommendationRepository.save(recommendation);

    }
}
