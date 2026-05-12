package com.solosystem.solo_play;

import javafx.animation.*;
import javafx.scene.shape.Circle;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.*;
import javafx.scene.*;
import javafx.scene.control.*;
import javafx.scene.effect.DropShadow;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.text.*;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.io.*;
import java.util.*;

public class MainFX extends Application {

    // =========================
    // PLAYER
    // =========================
    private String playerName = "Игрок";
    private double height = 170;
    private double weight = 60;

    private int level = 1;
    private int day = 1;
    private int streak = 0;

    private double xp = 0;
    private double nextXp = 1000;

    private double str = 5;
    private double hp = 100;
    private double energy = 100;
    private double fatigue = 0;
    private double muscles = 0;

    private String rank = "E";

    private int dailySecondsLeft = 86400;

    private boolean systemAccepted = false;

    private final ArrayList<String> inventory = new ArrayList<>();
    private final ArrayList<String> achievements = new ArrayList<>();

    private final File SAVE = new File("solo_save.dat");

    private Stage window;

    private final String BLUE = "#00f2ff";

    // =========================
    // START
    // =========================

    @Override
    public void start(Stage stage) {


        window = stage;

        window.setTitle("THE SYSTEM");

        loadProgress();

        startGlobalTimer();

        showIntro();

        window.show();

    }

    // =========================
    // 🌌 ЖИВОЙ HUD
    // =========================

    private void createParticles(Pane root) {

        Random random = new Random();

        for(int i = 0; i < 25; i++) {

            Circle particle = new Circle();

            particle.setRadius(random.nextInt(3) + 1);

            particle.setFill(Color.web(BLUE, 0.35));

            particle.setTranslateX(random.nextInt(600) - 300);
            particle.setTranslateY(random.nextInt(800) - 400);

            root.getChildren().add(particle);

            TranslateTransition move = new TranslateTransition(
                    Duration.seconds(random.nextInt(10) + 10),
                    particle
            );

            move.setByY(-200);

            move.setAutoReverse(true);

            move.setCycleCount(Animation.INDEFINITE);

            move.play();

            FadeTransition fade = new FadeTransition(
                    Duration.seconds(random.nextInt(4) + 2),
                    particle
            );

            fade.setFromValue(0.1);
            fade.setToValue(0.8);

            fade.setAutoReverse(true);

            fade.setCycleCount(Animation.INDEFINITE);

            fade.play();
        }
    }

    // =========================
    // INTRO
    // =========================

    private void showIntro() {

        VBox root = createBase();

        Text title = createText(
                "СИСТЕМА ОБНАРУЖИЛА ПОДХОДЯЩЕГО КАНДИДАТА",
                24,
                Color.web(BLUE),
                true
        );

        title.setWrappingWidth(500);
        title.setTextAlignment(TextAlignment.CENTER);

        Text desc = createText(
                "Вы выполнили условия чтобы стать Игроком.\n\nПринять систему?",
                17,
                Color.WHITE,
                false
        );

        desc.setTextAlignment(TextAlignment.CENTER);

        Button yes = createButton("ПРИНЯТЬ", e -> showProfileCreation());

        Button no = createButton("ОТКАЗАТЬСЯ", e -> showRefuseWarning());

        HBox buttons = new HBox(20, yes, no);
        buttons.setAlignment(Pos.CENTER);

        root.getChildren().addAll(title, desc, buttons);

        Scene scene = new Scene(root, 700, 500);

        window.setScene(scene);
    }
    // =========================
    // REFUSE
    // =========================

    private void showRefuseWarning() {

        VBox root = createBase();

        root.setStyle(
                "-fx-background-color: #140000;" +
                        "-fx-border-color: red;" +
                        "-fx-border-width: 2;"
        );

        Text title = createText(
                "СИСТЕМА НЕ ПРИНИМАЕТ ОТКАЗ",
                28,
                Color.RED,
                true
        );

        Text desc = createText(
                "Ваше сердцебиение остановится через 0.02 секунды.",
                18,
                Color.WHITE,
                false
        );

        Button accept = createButton(
                "ПРИНЯТЬ СИСТЕМУ",
                e -> showProfileCreation()
        );

        root.getChildren().addAll(title, desc, accept);

        window.setScene(new Scene(root, 700, 500));
    }

    // =========================
    // PROFILE CREATION
    // =========================

    private void showProfileCreation() {

        VBox root = createBase();

        Text title = createText(
                "СОЗДАНИЕ ПРОФИЛЯ ИГРОКА",
                24,
                Color.web(BLUE),
                true
        );

        TextField nameField = createField("Имя");
        TextField heightField = createField("Рост");
        TextField weightField = createField("Вес");

        Button create = createButton("СОЗДАТЬ", e -> {

            playerName = nameField.getText();

            try {
                height = Double.parseDouble(heightField.getText());
                weight = Double.parseDouble(weightField.getText());
            }
            catch (Exception ex) {
                height = 170;
                weight = 60;
            }

            systemAccepted = true;

            saveProgress();

            initMainMenu();
        });

        root.getChildren().addAll(
                title,
                nameField,
                heightField,
                weightField,
                create
        );

        window.setScene(new Scene(root, 700, 600));
    }

    // =========================
    // MAIN MENU
    // =========================

    private void initMainMenu() {

        updateRank();

        StackPane root = new StackPane();
        createParticles(root);

        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom,#08131f,#050507);"
        );

        Text bg = new Text(rank);

        bg.setFont(Font.font("Consolas", FontWeight.BOLD, 260));

        bg.setFill(Color.web(BLUE, 0.05));

        VBox content = new VBox(25);

        content.setPadding(new Insets(40));


        content.setAlignment(Pos.TOP_CENTER);

        UIAnimation(content);

        Text title = createText(
                "СТАТУС ИГРОКА",
                28,
                Color.web(BLUE),
                true
        );

        VBox stats = new VBox(10);

        Color energyColor = Color.LIMEGREEN;

        if(energy < 70)
            energyColor = Color.GOLD;

        if(energy < 35)
            energyColor = Color.RED;


        Color fatigueColor = Color.web("#00f2ff");

        if(fatigue > 50)
            fatigueColor = Color.ORANGE;

        if(fatigue > 80)
            fatigueColor = Color.RED;


        Button resetBtn = createButton("💀 СБРОСИТЬ СИСТЕМУ", e -> {
            Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
            alert.setTitle("ВНИМАНИЕ");
            alert.setHeaderText("Удалить весь прогресс?");
            alert.setContentText("Это действие нельзя отменить. Вы потеряете уровень и достижения.");

            if (alert.showAndWait().get() == ButtonType.OK) {
                resetProgress();
            }
        });

        resetBtn.setStyle(resetBtn.getStyle() + "-fx-border-color: red; -fx-text-fill: red;");

        content.getChildren().add(resetBtn);

        stats.getChildren().addAll(
                stat("👤 ИГРОК", playerName),
                stat("⚔ УРОВЕНЬ", String.valueOf(level)),
                stat("🏆 XP", (int)xp + " / " + (int)nextXp),
                stat("💪 STR", String.valueOf((int)str)),
                coloredStat(
                        "⚡ ENERGY",
                        (int)energy + "%",
                        energyColor
                ),

                coloredStat(
                        "🧠 FATIGUE",
                        (int)fatigue + "%",
                        fatigueColor
                ),
                stat("💪 MUSCLE", (int)muscles + "%"),
                stat("📅 DAY", String.valueOf(day)),
                stat("🔥 STREAK", streak + " DAYS"),
                stat("👑 РАНГ", rank)
        );

        ProgressBar xpBar = new ProgressBar(xp / nextXp);

        xpBar.setPrefWidth(350);

        xpBar.setStyle("-fx-accent:#00f2ff;");

        Button training = createButton(
                "⚔ ЕЖЕДНЕВНАЯ ТРЕНИРОВКА",
                e -> showDailyQuest()
        );

        Button boss = createButton(
                "👹 BOSS QUEST",
                e -> showBossQuest()
        );

        Button recoveryBtn = createButton(
                "🛏 RECOVERY",
                e -> showRecoveryMenu()
        );


        Button inventoryBtn = createButton(
                "🎒 INVENTORY",
                e -> showInventory()
        );


        Button achievementsBtn = createButton(
                "🏆 ДОСТИЖЕНИЯ",
                e -> showAchievements()
        );


        content.getChildren().addAll(
                title,
                stats,
                xpBar,
                training,
                boss,
                recoveryBtn,
                inventoryBtn,
                achievementsBtn
        );

        ScrollPane scroll = new ScrollPane();

        scroll.setContent(content);

        scroll.setFitToWidth(true);

        scroll.setStyle(
                "-fx-background: transparent;" +
                        "-fx-background-color: transparent;"
        );

        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        scroll.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);

        root.getChildren().addAll(bg, scroll);

        window.setScene(new Scene(root, 520, 820));
    }

    // =========================
    // DAILY QUEST
    // =========================

    private void showDailyQuest() {

        VBox root = createBase();

        Text title = createText(
                "ЕЖЕДНЕВНЫЙ КВЕСТ",
                26,
                Color.web(BLUE),
                true
        );

        Label timer = new Label();

        timer.setTextFill(Color.RED);

        timer.setFont(Font.font("Consolas", FontWeight.BOLD, 20));

        Timeline tl = new Timeline(new KeyFrame(Duration.seconds(1), e -> {

            int h = dailySecondsLeft / 3600;
            int m = (dailySecondsLeft % 3600) / 60;
            int s = dailySecondsLeft % 60;

            timer.setText(String.format("⏳ %02d:%02d:%02d", h, m, s));
        }));

        tl.setCycleCount(Animation.INDEFINITE);
        tl.play();

        String q1;
        String q2;
        String q3;
        String q4;

        if(day <= 5) {

            q1 = "10 ОТЖИМАНИЙ";
            q2 = "10 ПРИСЕДАНИЙ";
            q3 = "10 ПРЕСС";
            q4 = "БЕГ 500 М";

        }
        else if(day <= 10) {

            q1 = "20 ОТЖИМАНИЙ";
            q2 = "20 ПРИСЕДАНИЙ";
            q3 = "20 ПРЕСС";
            q4 = "БЕГ 1 КМ";

        }
        else if(day <= 20) {

            q1 = "35 ОТЖИМАНИЙ";
            q2 = "35 ПРИСЕДАНИЙ";
            q3 = "35 ПРЕСС";
            q4 = "БЕГ 2 КМ";

        }
        else if(day <= 30) {

            q1 = "50 ОТЖИМАНИЙ";
            q2 = "50 ПРИСЕДАНИЙ";
            q3 = "50 ПРЕСС";
            q4 = "БЕГ 3 КМ";

        }

        else if(day <= 40) {

            q1 = "60 ОТЖИМАНИЙ";
            q2 = "60 ПРИСЕДАНИЙ";
            q3 = "60 ПРЕСС";
            q4 = "БЕГ 4 КМ";

        }

        else if(day <= 50) {

            q1 = "80 ОТЖИМАНИЙ";
            q2 = "80 ПРИСЕДАНИЙ";
            q3 = "80 ПРЕСС";
            q4 = "БЕГ 5 КМ";

        }
        else if(day <= 70) {

            q1 = "100 ОТЖИМАНИЙ";
            q2 = "100 ПРИСЕДАНИЙ";
            q3 = "100ПРЕСС";
            q4 = "БЕГ 7 КМ";

        }
        else {

            q1 = "150 ОТЖИМАНИЙ";
            q2 = "150 ПРИСЕДАНИЙ";
            q3 = "150 ПРЕСС";
            q4 = "БЕГ 10 КМ";
        }

        CheckBox c1 = questCheck(q1);
        CheckBox c2 = questCheck(q2);
        CheckBox c3 = questCheck(q3);
        CheckBox c4 = questCheck(q4);

        Button surrender = createButton(
                "⚠ СДАТЬСЯ",
                e -> surrenderDailyQuest()
        );

        surrender.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-border-color: red;" +
                        "-fx-border-width: 2;" +
                        "-fx-text-fill: red;" +
                        "-fx-font-family: 'Consolas';" +
                        "-fx-font-size: 15;"
        );

        Button finish = createButton("✔ ЗАВЕРШИТЬ", e -> {

            boolean leveledUp = completeDailyQuest();

            tl.stop();

            if(!leveledUp) {
                initMainMenu();
            }
        });
        finish.setDisable(true);

        Runnable check = () -> {

            boolean done =
                    c1.isSelected() &&
                            c2.isSelected() &&
                            c3.isSelected() &&
                            c4.isSelected();

            finish.setDisable(!done);
        };

        c1.setOnAction(e -> check.run());
        c2.setOnAction(e -> check.run());
        c3.setOnAction(e -> check.run());
        c4.setOnAction(e -> check.run());

        root.getChildren().addAll(
                title,
                timer,
                c1,
                c2,
                c3,
                c4,
                finish,
                surrender
        );


        window.setScene(new Scene(root, 550, 700));
            }

    // =========================
    // COMPLETE QUEST
    // =========================
    private void surrenderDailyQuest() {

        streak--;

        if(streak < 0)
            streak = 0;

        xp -= 10;

        if(xp < 0)
            xp = 0;

        fatigue += 10;

        if(fatigue > 100)
            fatigue = 100;

        saveProgress();

        VBox root = createBase();

        Text title = createText(
                "⚠ КВЕСТ ПРОВАЛЕН",
                28,
                Color.RED,
                true
        );

        Text desc = createText(
                "-10 XP\n+10 FATIGUE\nSTREAK ПОТЕРЯН",
                18,
                Color.WHITE,
                false
        );

        Button back = createButton(
                "⬅ НАЗАД",
                e -> initMainMenu()
        );

        root.getChildren().addAll(
                title,
                desc,
                back
        );

        window.setScene(new Scene(root, 500, 420));
    }

    private boolean completeDailyQuest() {
        xp += 50;
        energy -= 15;
        fatigue += 10;
        muscles += 2;
        str += 1 + (muscles * 0.05);
        if(muscles > 100)
            muscles = 100;
        streak++;
        day++;
        if(energy < 20) {
            hp -= 5;
        }

        if(fatigue >= 80) {

            xp -= 15;

            hp -= 10;

            if(xp < 0)
                xp = 0;
        }

        if(energy < 0) energy = 0;
        if(xp >= nextXp) {
            level++;
            xp -= nextXp;
            nextXp *= 1.35;
            str += 2;
            hp += 10;
            energy = 100;
            fatigue = 0;
            showLevelUp();
            return true;
        }


        String achievementName = "🏆 LEVEL " + level;
        if (!achievements.contains(achievementName)) {
            achievements.add(achievementName);
        }

        if (streak > 0 && streak % 5 == 0) {
            String streakAchievement = "🔥 " + streak + " DAY STREAK";
            if (!achievements.contains(streakAchievement)) {
                achievements.add(streakAchievement);
            }
        }

        saveProgress();
        return false;
    }

    // =========================
    // BOSS QUEST
    // =========================

    private void showBossQuest() {

        VBox root = createBase();
        Text title = createText(
                "👹 BOSS QUEST",
                30,
                Color.RED,
                true
        );

        CheckBox c1 = questCheck("200 ОТЖИМАНИЙ");
        CheckBox c2 = questCheck("200 ПРИСЕДАНИЙ");
        CheckBox c3 = questCheck("10 МИН ПЛАНКА");
        CheckBox c4 = questCheck("БЕГ 15 КМ");

        if(level < 25) {

            VBox rootBlock = createBase();

            Text warn = createText(
                    "⚠ BOSS LOCKED\n\nТРЕБУЕТСЯ LEVEL 25",
                    24,
                    Color.RED,
                    true
            );

            Button back = createButton(
                    "⬅ НАЗАД",
                    e -> initMainMenu()
            );

            rootBlock.getChildren().addAll(warn, back);

            window.setScene(new Scene(rootBlock, 500, 400));

            return;
        }

        Button win = createButton("⚔ ПОБЕДИТЬ", e -> {

            xp += nextXp * 0.35;
            str += 20;
            hp += 30;

            if(!inventory.contains("Тот, кто превзошел предел")) {
                inventory.add("Тот, кто превзошел предел");
            }

            if(!achievements.contains("👹 Первый Босс Побежден")) {
                achievements.add("👹 Первый Босс Побежден");
            }

            saveProgress();

            initMainMenu();
        });

        win.setDisable(true);

        Runnable bossCheck = () -> {

            boolean done =
                    c1.isSelected() &&
                            c2.isSelected() &&
                            c3.isSelected() &&
                            c4.isSelected();

            win.setDisable(!done);
        };

        c1.setOnAction(e -> bossCheck.run());
        c2.setOnAction(e -> bossCheck.run());
        c3.setOnAction(e -> bossCheck.run());
        c4.setOnAction(e -> bossCheck.run());

        root.getChildren().addAll(
                title,
                c1,
                c2,
                c3,
                c4,
                win
        );

        window.setScene(new Scene(root, 600, 650));
    }


    // =========================
    // INVENTORY
    // =========================

    // =========================
    // ACHIEVEMENTS
    // =========================

    private void showAchievements() {

        VBox root = createBase();

        Text title = createText(
                "🏆 ДОСТИЖЕНИЯ",
                28,
                Color.GOLD,
                true
        );

        VBox list = new VBox(10);
        list.setAlignment(Pos.CENTER);

        if(achievements.isEmpty()) {

            list.getChildren().add(
                    createText(
                            "ДОСТИЖЕНИЙ ПОКА НЕТ",
                            16,
                            Color.GRAY,
                            false
                    )
            );
        }
        else {

            for(String a : achievements) {

                list.getChildren().add(
                        createText(a, 16, Color.WHITE, false)
                );
            }
        }

        Button back = createButton("⬅ НАЗАД", e -> initMainMenu());

        root.getChildren().addAll(title, list, back);

        window.setScene(new Scene(root, 500, 600));
    }

    // =========================
    // LEVEL UP
    // =========================



    private void showLevelUp() {

        StackPane root = new StackPane();
        showFloatingText(
                root,
                "LEVEL UP",
                Color.web("#00f2ff")
        );

        root.setStyle(
                "-fx-background-color: rgba(0,0,0,0.92);"
        );

        VBox box = new VBox(20);

        box.setAlignment(Pos.CENTER);

        Text system = createText(
                "[ SYSTEM ]",
                24,
                Color.web(BLUE),
                true
        );

        Text levelUp = createText(
                "LEVEL UP",
                52,
                Color.web(BLUE),
                true
        );

        Text reward = createText(
                "+2 STR\n+10 HP\nENERGY RESTORED",
                18,
                Color.WHITE,
                false
        );

        levelUp.setEffect(new DropShadow(40, Color.web(BLUE)));

        box.getChildren().addAll(
                system,
                levelUp,
                reward
        );

        root.getChildren().add(box);

        Scene scene = new Scene(root, 500, 320);

        window.setScene(scene);

        PauseTransition wait = new PauseTransition(Duration.seconds(3));

        wait.setOnFinished(e -> initMainMenu());

        wait.play();
    }

    // =========================
    // PENALTY
    // =========================

    private void applyPenalty() {

        Platform.runLater(() -> {

            VBox root = createBase();

            Text title = createText(
                    "PENALTY QUEST",
                    30,
                    Color.RED,
                    true
            );

            Text desc = createText(
                    "Система взымает штраф.",
                    18,
                    Color.WHITE,
                    false
            );

            level = 1;
            xp = 0;
            nextXp = 100;
            str = 5;
            hp = 100;
            energy = 100;
            streak = 0;

            Button btn = createButton("ПРИНЯТЬ", e -> initMainMenu());

            root.getChildren().addAll(title, desc, btn);

            window.setScene(new Scene(root, 500, 400));
        });
    }

    private void showOverloadWarning() {

        VBox warning = new VBox(20);

        warning.setAlignment(Pos.CENTER);

        warning.setStyle(
                "-fx-background-color: rgba(20,0,0,0.92);" +
                        "-fx-border-color: red;" +
                        "-fx-border-width: 3;"
        );

        Text title = createText(
                "⚠ OVERLOAD ⚠",
                34,
                Color.RED,
                true
        );

        Text desc = createText(
                "ОРГАНИЗМ ПЕРЕГРУЖЕН\n\n" +
                        "-10 HP\n" +
                        "-10 ENERGY\n" +
                        "-20 XP",
                18,
                Color.WHITE,
                false
        );

        Button ok = createButton(
                "ПОНЯТНО",
                e -> initMainMenu()
        );

        warning.getChildren().addAll(
                title,
                desc,
                ok
        );

        Scene scene = new Scene(
                warning,
                500,
                350
        );

        window.setScene(scene);
    }

    // =========================
// RECOVERY SYSTEM
// =========================

    private void showRecoveryMenu() {

        VBox root = createBase();

        Text title = createText(
                "RECOVERY SYSTEM",
                28,
                Color.web(BLUE),
                true
        );

        Text info = createText(
                "Восстановление тела и нервной системы.",
                14,
                Color.GRAY,
                false
        );

        VBox stats = new VBox(10);

        stats.getChildren().addAll(
                stat("⚡ ENERGY", (int)energy + "%"),
                stat("🧠 FATIGUE", (int)fatigue + "%"),
                stat("❤ HP", (int)hp + "%")
        );

        Button sleep = createButton(
                "😴 SLEEP",
                e -> {

                    energy += 40;
                    fatigue -= 30;
                    hp += 10;

                    if(energy > 100)
                        energy = 100;

                    if(fatigue < 0)
                        fatigue = 0;

                    if(hp > 100)
                        hp = 100;

                    saveProgress();

                    showRecoveryMenu();
                }
        );

        Button eat = createButton(
                "🍖 EAT FOOD",
                e -> {

                    energy += 20;
                    hp += 15;

                    if(energy > 100)
                        energy = 100;

                    if(hp > 100)
                        hp = 100;

                    saveProgress();

                    showRecoveryMenu();
                }
        );

        Button meditate = createButton(
                "🧘 MEDITATION",
                e -> {

                    fatigue -= 20;

                    if(fatigue < 0)
                        fatigue = 0;

                    saveProgress();

                    showRecoveryMenu();
                }
        );
        Button back = createButton(
                "⬅ BACK",
                e -> initMainMenu()
        );

        root.getChildren().addAll(
                title,
                info,
                stats,
                sleep,
                eat,
                meditate,
                back
        );

        window.setScene(new Scene(root, 500, 650));
    }

    // =========================
    // SAVE
    // =========================
    private void saveProgress() {

        try(PrintWriter out = new PrintWriter(SAVE)) {

            out.println(playerName);
            out.println(height);
            out.println(weight);
            out.println(level);
            out.println(day);
            out.println(streak);
            out.println(xp);
            out.println(nextXp);
            out.println(str);
            out.println(hp);
            out.println(energy);
            out.println(fatigue);
            out.println(muscles);
            for(String item : inventory) {
                out.println("ITEM:" + item);
            }

            for(String a : achievements) {
                out.println("ACH:" + a);
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
// RESET PROGRESS
// =========================
    private void resetProgress() {
        // 1. Возвращаем базовые значения (как при старте)
        this.playerName = "Игрок";
        this.height = 170;
        this.weight = 60;
        this.level = 1;
        this.day = 1;
        this.streak = 0;
        this.xp = 0;
        this.nextXp = 1000;
        this.str = 5;
        this.hp = 100;
        this.energy = 100;
        this.fatigue = 0;
        this.muscles = 0;
        this.rank = "E";
        this.systemAccepted = false;

        // 2. Очищаем списки
        this.inventory.clear();
        this.achievements.clear();

        // 3. Перезаписываем файл сохранения
        saveProgress();

        // 4. Отправляем игрока в самое начало (на экран ввода имени)
        showIntro();

        System.out.println("СИСТЕМА: Данные игрока полностью стерты.");
    }


    // =========================
    // LOAD
    // =========================

    private void loadProgress() {

        if(!SAVE.exists())
            return;

        try(Scanner sc = new Scanner(SAVE)) {

            playerName = sc.nextLine();
            height = Double.parseDouble(sc.nextLine());
            weight = Double.parseDouble(sc.nextLine());
            level = Integer.parseInt(sc.nextLine());
            day = Integer.parseInt(sc.nextLine());
            streak = Integer.parseInt(sc.nextLine());
            xp = Double.parseDouble(sc.nextLine());
            nextXp = Double.parseDouble(sc.nextLine());
            str = Double.parseDouble(sc.nextLine());
            hp = Double.parseDouble(sc.nextLine());
            energy = Double.parseDouble(sc.nextLine());
            fatigue = Double.parseDouble(sc.nextLine());
            muscles = Double.parseDouble(sc.nextLine());
            inventory.clear();
            achievements.clear();

            while(sc.hasNextLine()) {

                String line = sc.nextLine();

                if(line.startsWith("ITEM:")) {
                    inventory.add(line.replace("ITEM:", ""));
                }

                if(line.startsWith("ACH:")) {
                    achievements.add(line.replace("ACH:", ""));
                }
            }
        }
        catch (Exception e) {
            e.printStackTrace();
        }
    }

    // =========================
    // RANK
    // =========================

    private void updateRank() {

        double power =
                (str * 1.2) +
                        (muscles * 3) +
                        (streak * 0.8) +
                        level;

        if(power < 100)
            rank = "E";

        else if(power < 200)
            rank = "D";

        else if(power < 360)
            rank = "C";

        else if(power < 500)
            rank = "B";

        else if(power < 750)
            rank = "A";

        else if(power < 1100)
            rank = "S";

        else
            rank = "SS";
    }



    // =========================
    // UI
    // =========================

    private VBox createBase() {

        VBox v = new VBox(25);

        v.setAlignment(Pos.CENTER);

        v.setPadding(new Insets(35));

        v.setStyle(
                "-fx-background-color: linear-gradient(to bottom,#08131f,#050507);" +
                        "-fx-border-color:#00f2ff;" +
                        "-fx-border-width:2;"
        );

        return v;
    }

    private Button createButton(
            String text,
            javafx.event.EventHandler<javafx.event.ActionEvent> e
    ) {

        Button b = new Button(text);

        b.setStyle(
                "-fx-background-color: rgba(0,0,0,0.25);" +
                        "-fx-border-color:#00f2ff;" +
                        "-fx-border-width:2;" +
                        "-fx-text-fill:#00f2ff;" +
                        "-fx-font-family:'Consolas';" +
                        "-fx-font-size:15;" +
                        "-fx-background-radius:10;" +
                        "-fx-border-radius:10;"
        );

        b.setPadding(new Insets(12, 25, 12, 25));

        DropShadow glow =
                new DropShadow(
                        15,
                        Color.web(BLUE)
                );

        b.setEffect(glow);

        // 🌌 hover animation

        b.setOnMouseEntered(ev -> {

            b.setScaleX(1.05);
            b.setScaleY(1.05);

            b.setStyle(
                    "-fx-background-color: rgba(0,242,255,0.12);" +
                            "-fx-border-color:#00f2ff;" +
                            "-fx-border-width:2;" +
                            "-fx-text-fill:white;" +
                            "-fx-font-family:'Consolas';" +
                            "-fx-font-size:15;" +
                            "-fx-background-radius:10;" +
                            "-fx-border-radius:10;"
            );
        });

        b.setOnMouseExited(ev -> {

            b.setScaleX(1);
            b.setScaleY(1);

            b.setStyle(
                    "-fx-background-color: rgba(0,0,0,0.25);" +
                            "-fx-border-color:#00f2ff;" +
                            "-fx-border-width:2;" +
                            "-fx-text-fill:#00f2ff;" +
                            "-fx-font-family:'Consolas';" +
                            "-fx-font-size:15;" +
                            "-fx-background-radius:10;" +
                            "-fx-border-radius:10;"
            );
        });

        b.setOnAction(e);

        return b;
    }

    private Text createText(String t, int s, Color c, boolean bold) {

        Text text = new Text(t);

        text.setFill(c);

        text.setFont(
                Font.font(
                        "Consolas",
                        bold ? FontWeight.BOLD : FontWeight.NORMAL,
                        s
                )
        );

        return text;
    }

    private HBox stat(String l, String v) {

        HBox row = new HBox();

        row.setAlignment(Pos.CENTER_LEFT);

        row.setPadding(new Insets(12));

        row.setMaxWidth(360);

        row.setStyle(
                "-fx-background-color: rgba(0,242,255,0.05);" +
                        "-fx-border-color: rgba(0,242,255,0.25);" +
                        "-fx-border-width: 1;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-radius: 8;"
        );

        Text left = createText(
                l,
                15,
                Color.web("#7f8c9a"),
                false
        );

        Text right = createText(
                v,
                15,
                Color.WHITE,
                true
        );

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(
                left,
                spacer,
                right
        );

        // 🌌 hover эффект

        row.setOnMouseEntered(e -> {

            row.setStyle(
                    "-fx-background-color: rgba(0,242,255,0.10);" +
                            "-fx-border-color: #00f2ff;" +
                            "-fx-border-width: 1.5;" +
                            "-fx-background-radius: 8;" +
                            "-fx-border-radius: 8;"
            );
        });

        row.setOnMouseExited(e -> {

            row.setStyle(
                    "-fx-background-color: rgba(0,242,255,0.05);" +
                            "-fx-border-color: rgba(0,242,255,0.25);" +
                            "-fx-border-width: 1;" +
                            "-fx-background-radius: 8;" +
                            "-fx-border-radius: 8;"
            );
        });

        return row;
    }

    private CheckBox questCheck(String text) {


        CheckBox c = new CheckBox(text);

        c.setTextFill(Color.WHITE);

        c.setFont(Font.font("Consolas", 16));

        return c;
    }

    private TextField createField(String prompt) {

        TextField f = new TextField();

        f.setPromptText(prompt);

        f.setMaxWidth(250);

        f.setStyle(
                "-fx-background-color:#08131f;" +
                        "-fx-border-color:#00f2ff;" +
                        "-fx-text-fill:white;" +
                        "-fx-prompt-text-fill:gray;"
        );

        return f;
    }

    private HBox coloredStat(
            String l,
            String v,
            Color valueColor
    ) {

        HBox row = new HBox();

        row.setAlignment(Pos.CENTER_LEFT);

        row.setPadding(new Insets(12));

        row.setMaxWidth(360);

        row.setStyle(
                "-fx-background-color: rgba(0,242,255,0.05);" +
                        "-fx-border-color: rgba(0,242,255,0.25);" +
                        "-fx-border-width: 1;" +
                        "-fx-background-radius: 8;" +
                        "-fx-border-radius: 8;"
        );

        Text left = createText(
                l,
                15,
                Color.GRAY,
                false
        );

        Text right = createText(
                v,
                15,
                valueColor,
                true
        );

        right.setEffect(
                new DropShadow(
                        10,
                        valueColor
                )
        );

        Region spacer = new Region();

        HBox.setHgrow(spacer, Priority.ALWAYS);

        row.getChildren().addAll(
                left,
                spacer,
                right
        );

        return row;
    }



    private void UIAnimation(Node node) {

        FadeTransition fade = new FadeTransition(Duration.seconds(1), node);

        fade.setFromValue(0);
        fade.setToValue(1);

        fade.play();
    }

    // =========================
    // MAIN
    // =========================

    // =========================
    // 🎒 НОВАЯ СИСТЕМА ИНВЕНТАРЯ
    // =========================

//    private List<String> inventory = new ArrayList<>();

    private void showInventory() {

        VBox root = createGamePanel();

        Text title = neonText(
                "🎒 INVENTORY",
                28,
                Color.GOLD
        );

        Text info = normalText(
                "Добавляйте реальные вещи для тренировок.\n" +
                        "Позже система откроет новые упражнения.",
                15,
                Color.GRAY
        );

        VBox inventoryBox = new VBox(10);
        inventoryBox.setAlignment(Pos.CENTER_LEFT);
        inventoryBox.setPadding(new Insets(15));

        if (inventory.isEmpty()) {

            inventoryBox.getChildren().add(
                    normalText(
                            "ИНВЕНТАРЬ ПУСТ",
                            16,
                            Color.web("#888")
                    )
            );

        } else {

            for (String item : inventory) {

                inventoryBox.getChildren().add(
                        normalText(
                                "• " + item,
                                16,
                                Color.WHITE
                        )
                );
            }
        }

        Button addItem = createButton(
                "+ ДОБАВИТЬ ПРЕДМЕТ",
                e -> {

                    TextInputDialog dialog = new TextInputDialog();

                    dialog.setTitle("ИНВЕНТАРЬ");
                    dialog.setHeaderText("Что у вас есть для тренировок?");

                    Optional<String> result = dialog.showAndWait();

                    result.ifPresent(item -> {

                        inventory.add(item);

                        saveProgress();


                        showInventory();
                    });
                }
        );

        Button starter = createButton(
                "+ ДОБАВИТЬ БАЗОВЫЕ ВЕЩИ",
                e -> {

                    if (!inventory.contains("Гантели"))
                        inventory.add("Гантели");

                    if (!inventory.contains("Турник"))
                        inventory.add("Турник");

                    if (!inventory.contains("Скакалка"))
                        inventory.add("Скакалка");

                    if (!inventory.contains("Коврик"))
                        inventory.add("Коврик");

                    saveProgress();

                    showInventory();
                }
        );

        Button back = createButton(
                "⬅ НАЗАД",
                e -> initMainMenu()
        );

        VBox buttons = new VBox(12, addItem, starter, back);
        buttons.setAlignment(Pos.CENTER);

        root.getChildren().addAll(
                title,
                info,
                inventoryBox,
                buttons
        );

        Scene scene = new Scene(root, 500, 720);

        window.setScene(scene);
    }
    // =========================
    // 🛠 ДОПОЛНИТЕЛЬНЫЕ UI МЕТОДЫ
    // =========================

    private VBox createGamePanel() {

        VBox root = new VBox(20);

        root.setAlignment(Pos.TOP_CENTER);

        root.setPadding(new Insets(30));

        root.setStyle(
                "-fx-background-color: linear-gradient(to bottom,#08131f,#050507);" +
                        "-fx-border-color: #00f2ff;" +
                        "-fx-border-width: 2;"
        );

        return root;
    }

    private Text neonText(String content, int size, Color color) {

        Text text = new Text(content);

        text.setFont(Font.font("Consolas", FontWeight.BOLD, size));

        text.setFill(color);

        text.setEffect(new DropShadow(20, color));

        return text;
    }

    private Text normalText(String content, int size, Color color) {

        Text text = new Text(content);

        text.setFont(Font.font("Consolas", FontWeight.NORMAL, size));

        text.setFill(color);

        return text;
    }
    private void startGlobalTimer() {

        Timeline timer = new Timeline(

                new KeyFrame(
                        Duration.seconds(1),

                        e -> {

                            if(systemAccepted) {

                                dailySecondsLeft--;

                                if(dailySecondsLeft <= 0) {

                                    applyPenalty();

                                    dailySecondsLeft = 86400;
                                }
                            }
                        }
                )
        );

        timer.setCycleCount(Animation.INDEFINITE);

        timer.play();
    };

    private void showFloatingText(
            Pane root,
            String message,
            Color color
    ) {

        Text text = new Text(message);

        text.setFill(color);

        text.setFont(
                Font.font(
                        "Consolas",
                        FontWeight.BOLD,
                        28
                )
        );

        text.setEffect(new DropShadow(20, color));

        root.getChildren().add(text);

        text.setTranslateY(0);

        TranslateTransition move =
                new TranslateTransition(
                        Duration.seconds(2),
                        text
                );

        move.setByY(-120);

        FadeTransition fade =
                new FadeTransition(
                        Duration.seconds(2),
                        text
                );

        fade.setFromValue(1);
        fade.setToValue(0);

        ParallelTransition combo =
                new ParallelTransition(move, fade);

        combo.setOnFinished(e ->
                root.getChildren().remove(text)
        );

        combo.play();
    }


    public static void main(String[] args) {
        launch(args);
    }
}




