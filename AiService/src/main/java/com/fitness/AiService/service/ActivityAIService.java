package com.fitness.AiService.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonMappingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fitness.AiService.model.Activity;
import com.fitness.AiService.model.Recommendation;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

@Service
@Slf4j
@RequiredArgsConstructor
public class ActivityAIService {

    private final GeminiService geminiService;
    private final WebClient.Builder builder;

    public Recommendation generateRecommendation(Activity activity){
         String prompt=createPromptForActivity(activity);
         String aiResponse= geminiService.getAnswer(prompt);

         log.info("response from ai: " + aiResponse);
        return  processAiResponse(activity,aiResponse);

    }
    private Recommendation processAiResponse(Activity activity,String aiResponse){
        try{
            ObjectMapper mapper = new ObjectMapper();
            JsonNode rootNode=mapper.readTree(aiResponse);
            JsonNode textNode=rootNode.path("candidates")
                    .get(0)
                    .path("content")
                    .path("parts")
                    .get(0)
                    .path("text");

            String jsonContent=textNode.asText()
                    .replaceAll("```json\\n","")
                    .replaceAll("\\n```","")
                    .trim();

            log.info("parsed response from ai: " + jsonContent);

            JsonNode analysisJson=mapper.readTree(jsonContent);
            JsonNode analysisNode=analysisJson.path("analysis");
            StringBuilder fullAnalysis=new StringBuilder();
            addAnalysisSection(fullAnalysis,analysisNode,"overall","Overall:");
            addAnalysisSection(fullAnalysis,analysisNode,"pace","Pace:");
            addAnalysisSection(fullAnalysis,analysisNode,"heartRate","HeartRate:");
            addAnalysisSection(fullAnalysis,analysisNode,"caloriesBurned","CaloriesBurned:");

            List<String> improvements = extractImprovements(analysisJson.path("improvements"));
            List<String> suggestions = extractSuggestions(analysisJson.path("suggestions"));
            List<String> safety = extractSafetyGuidelines(analysisJson.path("safety"));

            return Recommendation.builder()
                    .activityId(activity.getId())
                    .userId(activity.getUserId())
                    .activityType(activity.getType())
                    .recommendation(fullAnalysis.toString().trim())
                    .improvements(improvements)
                    .suggestions(suggestions)
                    .safety(safety)
                    .createdAt(LocalDateTime.now())
                    .build();

        }  catch (Exception e) {
            e.printStackTrace();
            return CreateDefaultRecommendation(activity);
        }

    }

    private Recommendation CreateDefaultRecommendation(Activity activity) {
        return Recommendation.builder()
                .activityId(activity.getId())
                .userId(activity.getUserId())
                .activityType(activity.getType())
                .recommendation("unable to generate detailed analysis at the moment")
                .improvements(Collections.singletonList("continue with your planned schedule"))
                .suggestions(Collections.singletonList("consider consulting a professional trainer"))
                .safety(Arrays.asList(
                        "Always warm up before exercise",
                        "stay hydrated",
                        "listen to you body"
                ))
                .createdAt(LocalDateTime.now())
                .build();

    }

    private List<String> extractSafetyGuidelines(JsonNode safetyNode) {
        List<String> safety=new ArrayList<>();
        if(safetyNode.isArray()){
            safetyNode.forEach(item->safety.add(item.asText()));
        }
        return safety.isEmpty()?Collections.singletonList("follow general safety guidelines"):safety;

    }

    private List<String> extractSuggestions(JsonNode suggestionsNode) {
        List<String> suggestions = new ArrayList<>();
        if(suggestionsNode.isArray()){
            suggestionsNode.forEach(suggestion->{
                String workout=suggestion.path("workout").asText();
                String description= suggestion.path("description").asText();
                suggestions.add(String.format("%s: %s" ,workout,description));

            });
        }
        return suggestions.isEmpty()?Collections.singletonList("no specific suggestions"):suggestions;
    }

    private List<String> extractImprovements(JsonNode improvementsNode) {
        List<String> improvements=new ArrayList<>();
        if(improvementsNode.isArray()){
            improvementsNode.forEach(improvement->{
                String area=improvement.path("area").asText();
                String detail= improvement.path("recommendations").asText();
                improvements.add(String.format("%s: %s" ,area,detail));

            });
        }
  return improvements.isEmpty()?
          Collections.singletonList("no specific improvements provided"):
          improvements;
    }

    private void addAnalysisSection(StringBuilder fullAnalysis, JsonNode analysisNode, String key, String prefix) {
        if(!analysisNode.path(key).isMissingNode()){
            fullAnalysis.append(prefix)
                    .append(analysisNode.path(key).asText())
                    .append("\n\n");
        }
    }

    private String createPromptForActivity(Activity activity) {
        return String.format("""
                Analyze this fitness activity and provide detailed recommendations in the below  JSON  format:
                {
                "analysis":{
                    "overall": "overall analysis here",
                    "pace" : "pace analysis  here",
                    "heartRate" : "heartRate analysis here",
                    "caloriesBurned" : "calories analysis here",
                },
                "improvements":[
                {
                   "area" : "Area name",
                   "recommendations" : "Detailed recommendations"
                  }
                 ],
                 "suggestions": [
                 {
                   "workout": "workout name",
                   "description: "detailed workout description"
                   }
                  ],
                  "safety":[
                  "Safety point 1",
                  "Safety point 2"
                 ]
                 }
                 Analyze this activity:
                 Activity Type: %s
                 Duration: %d minutes
                 Calories Burned: %d
                 Additional Metrics: %s
                 
                 provide detailed analysis focusing on performance,improvements, next workout suggestions and safety guidelines,
                 Ensure the response follows the exact JSON format shown above.
                """,
                   activity.getType(),
                   activity.getDuration(),
                   activity.getCaloriesBurned(),
                   activity.getAdditionalMetrics()
                );
    }
}
