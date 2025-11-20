package sayyeed.dev.turinaiagent.service;

import org.springframework.stereotype.Service;
import org.telegram.telegrambots.meta.api.methods.send.SendChatAction;
import org.telegram.telegrambots.meta.api.methods.send.SendMessage;
import org.telegram.telegrambots.meta.api.objects.Update;
import org.telegram.telegrambots.meta.exceptions.TelegramApiException;
import org.telegram.telegrambots.meta.generics.TelegramClient;

@Service
public class MessageService {

    private final TelegramClient telegramClient;
    private final UserService userService;
    private final GeminiChatService geminiChatService;

    public MessageService(TelegramClient telegramClient, UserService userService, GeminiChatService geminiChatService) {
        this.telegramClient = telegramClient;
        this.userService = userService;
        this.geminiChatService = geminiChatService;
    }

    public void handleMessage(Update update) {

        if (!update.hasMessage() || !update.getMessage().hasText()) {
            return; // ignore unsupported messages (photos, stickers, etc.)
        }

        Long chatId = update.getMessage().getChatId();
        String userName = update.getMessage().getFrom().getFirstName();
        String text = update.getMessage().getText().trim();

        switch (text) {
            case "/start" -> handleStart(chatId, userName);
            default -> handleDefault(chatId, text);
        }

    }

    private void handleStart(Long chatId, String userName) {
        userService.userOnboarding(chatId, userName);
        sendMessage(chatId, "Assalomu alaykum!\n" +
                "Toshkent shahridagi Turin Politexnika Universiteti rasmiy AI yordamchisiga xush kelibsiz.\n" +
                "Bu yerda siz ta’lim yo‘nalishlari, kontrakt narxlari, imtihon sanalari va qabul jarayoni haqida aniq ma’lumot olishingiz mumkin.  \n" +
                "Savolingizni yozing — mamnuniyat bilan yordam beraman!\n" +
                "\n" +
                "Здравствуйте!\n" +
                "Добро пожаловать в официальный AI-помощник Туринского Политехнического Университета в Ташкенте.\n" +
                "Здесь вы можете получить точную информацию о программах обучения, стоимости, датах экзаменов и правилах поступления.\n" +
                "Напишите ваш вопрос — я с удовольствием помогу!\n" +
                "\n" +
                "Welcome!  \n" +
                "You are now using the official AI assistant of Turin Polytechnic University in Tashkent.\n" +
                "I can help you with program details, tuition fees, exam dates, and admission information.\n" +
                "Feel free to ask — I’m happy to assist!\n");
    }

    private void handleDefault(Long chatId, String text) {
        String userId = userService.getUserId(chatId);
        if (userId == null) {
            sendMessage(chatId,"Sorry somthing went wrong 😓. Please /start again");
        }else {
            sendTypingAction(chatId);
            sendMessage(chatId, geminiChatService.askAI(userId, text));
        }
    }

    private void sendMessage(Long chatId, String text) {
        SendMessage message = SendMessage.builder()
                .chatId(String.valueOf(chatId))
                .text(text)
                .build();

        try {
            telegramClient.execute(message);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }

    private void sendTypingAction(Long chatId) {
        SendChatAction chatAction = SendChatAction.builder()
                .chatId(String.valueOf(chatId))
                .action("typing")
                .build();

        try {
            telegramClient.execute(chatAction);
        } catch (TelegramApiException e) {
            e.printStackTrace();
        }
    }


    public void handleCallbackQuery(Update update) {
        String callbackData = update.getCallbackQuery().getData();
        Long chatId = update.getCallbackQuery().getMessage().getChatId();
        System.out.println("Callback received: " + callbackData);
    }
}
