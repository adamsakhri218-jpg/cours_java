package org.example.ebankbot.telegram;

import jakarta.annotation.PostConstruct;
import org.example.ebankbot.agents.EbankAIAgent;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.content.Media;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Component;
import org.springframework.util.MimeTypeUtils;
import org.telegram.telegrambots.bots.TelegramLongPollingBot;
import org.telegram.telegrambots.meta.TelegramBotsApi;
import org.telegram.telegrambots.meta.api.methods.ActionType;
import org.telegram.telegrambots.meta.api.methods.GetFile;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.File;
import org.telegram.telegrambots.meta.api.objects.Message;
import org.telegram.telegrambots.meta.api.objects.PhotoSize;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.updatesreceivers.DefaultBotSession;

import java.util.ArrayList;
import java.util.List;

@Profile("telegram")
@Component
public class TelegramBot extends TelegramLongPollingBot {
    // Telegram refuse les messages de plus de 4096 caracteres
    private static final int MAX_LENGTH = 4096;

    @Value("${telegram.token}")
    private String telegramBotToken;
    @Value("${telegram.username}")
    private String telegramBotUsername;
    private EbankAIAgent aiAgent;

    public TelegramBot(EbankAIAgent aiAgent) {
        this.aiAgent = aiAgent;
    }

    @PostConstruct
    public void registerTelegramBot() {
        try {
            TelegramBotsApi api = new TelegramBotsApi(DefaultBotSession.class);
            api.registerBot(this);
        } catch (TelegramApiException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onUpdateReceived(Update update) {
        if (!update.hasMessage()) return;
        try {
            Message message = update.getMessage();
            Long chatId = message.getChatId();
            String query = message.hasText() ? message.getText() : message.getCaption();

            List<Media> mediaList = new ArrayList<>();
            if (message.hasPhoto()) {
                // Telegram envoie la photo en plusieurs tailles, la derniere est la plus grande
                List<PhotoSize> photos = message.getPhoto();
                GetFile getFile = new GetFile(photos.get(photos.size() - 1).getFileId());
                File file = execute(getFile);
                mediaList.add(Media.builder()
                        .mimeType(MimeTypeUtils.IMAGE_JPEG)
                        .data(new UrlResource(file.getFileUrl(getBotToken())))
                        .build());
            }
            if (query == null && mediaList.isEmpty()) return;

            UserMessage userMessage = UserMessage.builder()
                    .text(query != null ? query : "Décris cette image")
                    .media(mediaList)
                    .build();
            sendTypingQuestion(chatId);
            String answer = aiAgent.chat(new Prompt(userMessage));
            sendTextMessage(chatId, answer);
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public String getBotUsername() {
        return telegramBotUsername;
    }

    @Override
    public String getBotToken() {
        return telegramBotToken;
    }

    private void sendTextMessage(long chatId, String text) throws TelegramApiException {
        for (int i = 0; i < text.length(); i += MAX_LENGTH) {
            String part = text.substring(i, Math.min(text.length(), i + MAX_LENGTH));
            execute(new SendMessage(String.valueOf(chatId), part));
        }
    }

    // affiche "en train d'ecrire..." pendant que le LLM prepare la reponse
    private void sendTypingQuestion(long chatId) throws TelegramApiException {
        SendChatAction sendChatAction = new SendChatAction();
        sendChatAction.setChatId(String.valueOf(chatId));
        sendChatAction.setAction(ActionType.TYPING);
        execute(sendChatAction);
    }
}
