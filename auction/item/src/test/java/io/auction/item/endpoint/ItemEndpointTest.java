package io.auction.item.endpoint;

import io.auction.item.command.CreateItem;
import io.auction.item.service.ItemService;
import io.auction.language.Identity;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
public class ItemEndpointTest {

  @Autowired
  private MockMvc mockMvc;

  @Autowired
  private ItemService itemService;

  @Test
  public void testQueryItem() throws Exception {
    // given
    String itemName = "Test Item";
    CreateItem command = new CreateItem();
    command.setName(itemName);
    command.identity(new Identity("user-001", "test@test.com", "Tester"));

    String itemId = itemService.createItem(command);

    // when & then
    mockMvc.perform(get("/{itemId}", itemId)
            .header("query", "QueryItem")
            .accept(MediaType.APPLICATION_JSON))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.itemId").value(itemId))
        .andExpect(jsonPath("$.name").value(itemName));
  }

}
