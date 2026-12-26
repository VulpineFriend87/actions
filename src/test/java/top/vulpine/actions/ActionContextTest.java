package top.vulpine.actions;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import top.vulpine.actions.action.ActionContext;
import top.vulpine.commons.text.Colorize;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Checks which placeholder values reach a chat line as text and which as markup.
 */
class ActionContextTest {

    private static final String RANK = "<gradient:#FFA7CE:#FFFFFF><bold>Learner</bold></gradient>";

    @BeforeEach
    void setUp() {
        Actions.placeholders(null);
    }

    private static ActionContext.Builder builder() {
        return ActionContext.builder(new FakeScheduler().platform());
    }

    @Test
    @DisplayName("a value shows its tags as text")
    void valueIsLiteral() {

        ActionContext context = builder().value("name", "<red>Bob").build();

        assertEquals("Hi <red>Bob", Colorize.plain(context.expand("Hi %name%")));
    }

    @Test
    @DisplayName("a markup value is rendered")
    void markupIsRendered() {

        ActionContext context = builder().markup("rank", RANK).build();

        assertEquals("Now " + RANK, context.expand("Now %rank%"));
        assertEquals("Now Learner", Colorize.plain(context.expand("Now %rank%")));
    }

    @Test
    @DisplayName("markup does not carry over to the other values")
    void markupIsPerKey() {

        ActionContext context = builder().value("player", "<red>Bob").markup("rank", RANK).build();

        assertEquals("<red>Bob is Learner", Colorize.plain(context.expand("%player% is %rank%")));
    }

    @Test
    @DisplayName("setting a key again as a value makes it literal")
    void valueReplacesMarkup() {

        ActionContext context = builder().markup("name", "<red>A").value("name", "<red>B").build();

        assertEquals("<red>B", Colorize.plain(context.expand("%name%")));
    }

    @Test
    @DisplayName("a derived context keeps markup, and its extra values are literal")
    void derivedContext() {

        ActionContext context = builder().markup("rank", RANK).build().with(Map.of("name", "<red>Bob"));

        assertEquals("<red>Bob is Learner", Colorize.plain(context.expand("%name% is %rank%")));
    }
}
