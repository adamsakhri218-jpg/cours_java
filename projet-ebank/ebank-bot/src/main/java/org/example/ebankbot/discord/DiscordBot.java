package org.example.ebankbot.discord;

import com.zgamelogic.discord.annotations.DiscordController;
import com.zgamelogic.discord.annotations.DiscordMapping;
import net.dv8tion.jda.api.events.message.MessageReceivedEvent;
import org.example.ebankbot.agents.EbankAIAgent;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.context.annotation.Profile;

@Profile("discord")
@DiscordController
public class DiscordBot {
    // Discord refuse les messages de plus de 2000 caracteres
    private static final int MAX_LENGTH = 2000;
    private EbankAIAgent ebankAIAgent;

    public DiscordBot(EbankAIAgent ebankAIAgent) {
        this.ebankAIAgent = ebankAIAgent;
    }

    @DiscordMapping
    private void perform(MessageReceivedEvent event) {
        // on ignore les messages envoyes par un bot (dont le notre)
        if (event.getAuthor().isBot()) return;
        String query = event.getMessage().getContentRaw();
        if (query.isBlank()) return;
        String response = ebankAIAgent.chat(new Prompt(query));
        for (int i = 0; i < response.length(); i += MAX_LENGTH) {
            String part = response.substring(i, Math.min(response.length(), i + MAX_LENGTH));
            event.getChannel().sendMessage(part).queue();
        }
    }
}
