package com.example.newsfeedsystemdesign.bdd;

import com.example.newsfeedsystemdesign.modules.socialgraph.RelationshipEntity;
import com.example.newsfeedsystemdesign.modules.socialgraph.RelationshipRepository;
import io.cucumber.java.en.And;
import io.cucumber.java.en.Given;
import io.cucumber.java.en.Then;
import io.cucumber.java.en.When;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.OffsetDateTime;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

public class FeedStepDefinitions {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private RelationshipRepository relationshipRepository;

    private MvcResult lastResult;

    @Given("user {string} is followed by {string}")
    public void userIsFollowedBy(String followeeId, String followerId) {
        relationshipRepository.save(new RelationshipEntity(
                UUID.randomUUID().toString(), followerId, followeeId, OffsetDateTime.now()));
    }

    @When("{string} publishes a post with content {string}")
    public void publishesPost(String userId, String content) throws Exception {
        lastResult = mockMvc.perform(post("/v1/me/feed")
                        .header("Authorization", "Bearer " + userId)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"content\":\"" + content + "\",\"media_urls\":[]}"))
                .andReturn();
    }

    @When("an unauthenticated user requests the feed")
    public void unauthenticatedFeedRequest() throws Exception {
        lastResult = mockMvc.perform(get("/v1/me/feed")).andReturn();
    }

    @Then("the publish response status is {int}")
    @Then("the response status is {int}")
    public void responseStatusIs(int status) {
        assertThat(lastResult.getResponse().getStatus()).isEqualTo(status);
    }

    @And("{string} retrieves their feed containing {string}")
    public void retrievesFeedContaining(String userId, String expectedContent) throws Exception {
        String body = "";
        for (int i = 0; i < 20; i++) {
            MvcResult res = mockMvc.perform(get("/v1/me/feed")
                            .header("Authorization", "Bearer " + userId))
                    .andReturn();
            body = res.getResponse().getContentAsString();
            if (body.contains(expectedContent)) {
                break;
            }
            Thread.sleep(50);
        }
        assertThat(body).contains(expectedContent);
    }
}
