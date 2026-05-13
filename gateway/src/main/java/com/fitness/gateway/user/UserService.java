package com.fitness.gateway.user;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.reactive.function.client.WebClientResponseException;
import reactor.core.publisher.Mono;

//interacts with user service
@Service
@RequiredArgsConstructor
@Slf4j
public class UserService {

    private final WebClient userServiceWebClient;

    public Mono<Boolean> validateUser(String userId){
        //making a web request from acticyt service use a webClient config to userService to validate the user

            log.info("calling validateUser()");
            return userServiceWebClient.get()
                    .uri("api/users/{userId}/validate",userId)
                    .retrieve()
                    .bodyToMono(Boolean.class)    //converts the response of the api endpoint t a boolean tupe (true or false )
                    .onErrorResume(WebClientResponseException.class, e->{
                    if(e.getStatusCode()==HttpStatus.NOT_FOUND)
                        return Mono.error(new RuntimeException("User not found"+userId));
                    else if(e.getStatusCode()==HttpStatus.BAD_REQUEST)
                        return Mono.error(new RuntimeException("Invalid request"+userId));
                    return Mono.error(new RuntimeException("Unexpected error"+e.getMessage()));
                    });



    }


    public Mono<UserResponse> registerUser(RegisterRequest request) {
        log.info("calling user registration for userId() : " + request.getEmail());
        return userServiceWebClient.post()
                .uri("api/users/register")
                .bodyValue(request)
                .retrieve()
                .bodyToMono(UserResponse.class)    //converts the response of the api endpoint t a boolean tupe (true or false )
                .onErrorResume(WebClientResponseException.class, e->{
                    if(e.getStatusCode()==HttpStatus.BAD_REQUEST)
                        return Mono.error(new RuntimeException("bad request " + request.getEmail() ));
                    else if(e.getStatusCode()==HttpStatus.INTERNAL_SERVER_ERROR)
                        return Mono.error(new RuntimeException("server error "));
                    return Mono.error(new RuntimeException("Unexpected error"+e.getMessage()));
                });
    }
}
