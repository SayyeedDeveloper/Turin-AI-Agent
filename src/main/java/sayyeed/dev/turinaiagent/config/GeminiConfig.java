package sayyeed.dev.turinaiagent.config;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.chat.client.advisor.vectorstore.QuestionAnswerAdvisor;
import org.springframework.ai.chat.model.ChatModel;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.pgvector.PgVectorStore;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class GeminiConfig {

    @Bean
    public ChatClient chatClient(ChatModel chatModel, PgVectorStore vectorStore) {

        SearchRequest searchRequest = SearchRequest.builder()
                .topK(5)                   // retrieve 5 chunks instead of 1
                .similarityThreshold(0.2)  // allow natural language queries
                .build();

        QuestionAnswerAdvisor qaAdvisor =
                QuestionAnswerAdvisor.builder(vectorStore)
                        .searchRequest(searchRequest)  // apply search settings
                        .build();

        return ChatClient.builder(chatModel)
                .defaultAdvisors(
                        qaAdvisor
                )
                .build();
    }

}
