package com.aiko.ses;
import com.aiko.ses.model.*;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

public class Main {
    private enum NavigationResult {
        MAIN_MENU,
        ENGINEER_LIST,
        REGISTER_ENGINEER,
        SEARCH_ENGINEER,
        PROJECT_LIST,
        REGISTER_PROJECT,
        SEARCH_PROJECT,
        PROJECT_DETAIL
    }
    private static final Scanner scanner = new Scanner(System.in);
    private static final EngineerStore engineerStore = new EngineerStore();
    private static final ProjectStore projectStore = new ProjectStore();
    private static final ParticipationStore participationStore = new ParticipationStore();
    private static final AssignService assignService = new AssignService(participationStore);

    public static void main(String[] args) {
        while (true) {
            System.out.println("========================");
            System.out.println();
            System.out.println("=   エンジニア管理ツール   =");
            System.out.println();
            System.out.println("========================");
            System.out.println();
            System.out.println("- メインメニュー -");
            System.out.println();
            System.out.println("[1] エンジニア登録");
            System.out.println("[2] エンジニア検索");
            System.out.println("[3] 案件登録");
            System.out.println("[4] 案件検索");
            System.out.println("[E] プログラム終了");
            System.out.println();
            System.out.println("メニュー番号を選択してください");
            String input = scanner.nextLine();
            if (Objects.equals(input, "E")) {
                System.out.println("プログラムを終了します");
                return;
            }
            callMainProcess(input);
        }
    }
    private static void callMainProcess(String input) {
        switch (input) {
            case "1": mainFeatureController(NavigationResult.REGISTER_ENGINEER);
                break;
            case "2": mainFeatureController(NavigationResult.SEARCH_ENGINEER);
                break;
            case "3": mainFeatureController(NavigationResult.REGISTER_PROJECT);
                break;
            case "4": mainFeatureController(NavigationResult.SEARCH_PROJECT);
                break;
            case "S":
                System.out.println("デバッグ用隠し機能です");
                engineerStore.createEngineer("あいこ", 45, "Java");
                engineerStore.createEngineer("太郎", 100, "Java", "SQL", "python");
                System.out.println("エンジニアを2名登録しました");
                projectStore.createProject("A社基幹システム改修", 40, 60, LocalDate.parse("2026-04-01"), LocalDate.parse("2027-03-31"));
                projectStore.createProject("B社基幹システム改修", 40, 60, LocalDate.parse("2026-04-01"), LocalDate.parse("2027-03-31"), "python");
                System.out.println("案件を2件登録しました");
            default:
                System.out.println();
                System.out.println("***************************");
                System.out.println("1~4の整数か、Eを入力してください");
                System.out.println("***************************");
                System.out.println();
                return;
        }
        System.out.println("メインメニューに戻ります");
    }

    // 基本機能のコントローラー（実装途中；使うときに遷移先を追加）
    private static void mainFeatureController(NavigationResult navi) {
        NavigationResult nextFeaturePage = navi;
        while(true) {
            switch (nextFeaturePage) {
                case ENGINEER_LIST:
                    nextFeaturePage = displayEngineerListScreen(engineerStore.getEngineers(), false).navigationResult;
                    break;
                case REGISTER_ENGINEER:
                    nextFeaturePage = registerEngineer();
                    break;
                case SEARCH_ENGINEER:
                    nextFeaturePage = searchEngineerScreen(false, NavigationResult.MAIN_MENU).navigationResult;
                    break;
                case PROJECT_LIST:
                    nextFeaturePage = displayProjectListScreen(projectStore.getProjects());
                    break;
                case REGISTER_PROJECT:
                    nextFeaturePage = registerProject();
                    break;
                case SEARCH_PROJECT:
                    nextFeaturePage = searchProjectScreen();
                    break;
                default:
                    return;
            }
        }
    }

    private static NavigationResult registerEngineer() {
        System.out.println("エンジニア氏名, 単価, スキルを順番に聞いていきます");
        System.out.println("まずはエンジニア氏名を教えてください");
        // エンジニア名振り分け処理
        String engineerName;
        while (true) {
            String engineerNameInput = scanner.nextLine();
            switch (engineerNameInput) {
                case "":
                    // エラーメッセージ(使い方を表示)
                    System.out.println();
                    System.out.println("***************************");
                    System.out.println("エンジニア氏名を入力してください");
                    System.out.println("***************************");
                    System.out.println();
                    continue; // 無限ループ
                case "M":
                case "B":
                    return NavigationResult.MAIN_MENU;
                default:
                    engineerName = engineerNameInput;
                    break;
            }
            // エンジニア名が入力されたときだけループを抜ける
            break;
        }
        System.out.println("エンジニア名が入力されました: " + engineerName);
        // 単価振り分け処理
        int price;
        while (true) {
            System.out.println("単価を教えてください(1以上の整数)");
            String priceInput = scanner.nextLine();
            if (Objects.equals(priceInput, "M") || Objects.equals(priceInput, "B")) {
                return NavigationResult.MAIN_MENU;
            }
            try {
                int inputNum = Integer.parseInt(priceInput);
                // 正の整数なら単価として処理する
                if (inputNum > 0) {
                    price = inputNum;
                    break;
                }
                System.out.println("1以上の数値を入力してください");
                // 0ならループに戻る
            } catch (NumberFormatException e) {
                // 整数に変換できない場合はループに戻る
                System.out.println("入力できる範囲の整数を入力してください");
            }
        }
        System.out.println("単価が入力されました: " + price + "です");
        // スキル振り分け処理
        List<String> inputSkills = new ArrayList<>();
        List<String> skills = new ArrayList<>();
        System.out.println("スキルを教えてください(カンマ区切り)");
        System.out.println("スキルを登録しない場合は入力無しでOK");
        String skillsInputStr = scanner.nextLine();
        if (Objects.equals(skillsInputStr, "M") || Objects.equals(skillsInputStr, "B")) {
            System.out.println("メインメニューに戻ります");
            return NavigationResult.MAIN_MENU;
        }
        StringBuilder skillsListByComma = new StringBuilder();
        if (!Objects.equals(skillsInputStr, "")) {
            // スキルが入力されたたら配列にいれる
            Collections.addAll(inputSkills, skillsInputStr.split(","));
            if (!inputSkills.isEmpty()) {
                for (String inputSkill : inputSkills) {
                    String skill = inputSkill.trim();
                    if (!skill.isEmpty()) {
                        skills.add(skill);
                    }
                }
                if (!skills.isEmpty()) {
                    for (int i = 0; i < skills.size(); i++) {
                        skillsListByComma.append(skills.get(i));
                        if (i < skills.size() - 1) {
                            skillsListByComma.append(",");
                        }
                    }
                    System.out.println("スキルを登録しました: " + skillsListByComma);
                }
            }
        }
        if (skills.isEmpty()) {
            // 空文字、空白またはカンマのみの入力ならスキルを登録しない
            System.out.println("スキルを登録しません");
        }
        System.out.println("エンジニア登録内容を受け取りました。");
        System.out.println("エンジニア名: " + engineerName);
        System.out.println("目安単価: " + price);
        System.out.println("スキル: "
                + (skills.isEmpty() ? "なし" : skillsListByComma));
        System.out.println("こちらの内容で登録してよろしいですか？");
        if (askForConfirmation()) {
            // 登録メイン処理
            // skillsはStringに変換して渡す
            Engineer engineer = engineerStore.createEngineer(engineerName, price, skills.toArray(new String[0]));
            System.out.println("エンジニアを登録しました。エンジニア詳細画面に移動します");
            return displayEngineerDetails(engineer, NavigationResult.ENGINEER_LIST);
        } else {
            return NavigationResult.REGISTER_ENGINEER;
        }
    }
    private static EngineerSelectionResult searchEngineerScreen(boolean forAssignment, NavigationResult backDestinationNavigation) {
        String backDestinationNavigationStr;
        switch (backDestinationNavigation){
            case PROJECT_DETAIL -> backDestinationNavigationStr = "案件詳細画面";
            case MAIN_MENU -> backDestinationNavigationStr = "メインメニュー";
            default -> backDestinationNavigationStr = "呼び出し元画面";
        }

        while(true) {
            System.out.println("======== エンジニア検索画面 ========");
            EngineerSelectionResult engineerSelectionResult;
            System.out.println("検索方法を指定してください。");
            System.out.println("1-> 特殊検索条件指定 / 2-> ID検索 / 3-> 全件表示");
            System.out.println("通常メニュー: M-> メインメニュー / B-> " + backDestinationNavigationStr);
            String input = scanner.nextLine();
            switch (input) {
                case "1":
                    engineerSelectionResult = searchEngineersBySkillAndAssignStatus(forAssignment);
                    break;
                case "2":
                    engineerSelectionResult = searchEngineerByIdScreen(forAssignment);
                    break;
                case "3":
                    engineerSelectionResult = displayEngineerListScreen(engineerStore.getEngineers(), forAssignment);
                    break;
                case "B":
                    return new EngineerSelectionResult(backDestinationNavigation, null);
                case "M":
                    // Mが入力されたらメインメニューに戻る
                    return new EngineerSelectionResult(NavigationResult.MAIN_MENU, null);
                default:
                    System.out.println("1 / 2 / 3 のいずれかを入力してください。");
                    continue;
            }
            NavigationResult navigationResult = engineerSelectionResult.navigationResult;
            if (navigationResult != NavigationResult.SEARCH_ENGINEER) {
                return engineerSelectionResult;
            }
        }
    }

    private static EngineerSelectionResult displayEngineerListScreen(
            List<Engineer> engineers, boolean forAssignment) {
        System.out.println("======== エンジニア一覧画面 ========");
        final int engineerListSize = engineers.size();

        if (engineerListSize == 0) {
            System.out.println("該当するエンジニアが見つかりません");
            return new EngineerSelectionResult(NavigationResult.SEARCH_ENGINEER, null);
        }
        System.out.println(engineerListSize + "件見つかりました。");
        while(true) {
            System.out.println("閲覧したいエンジニアの行番号を選択してください。");
            System.out.println("通常メニュー: M-> メインメニュー / B-> エンジニア検索画面");
            printEngineerList(engineers);
            String input = scanner.nextLine();
            switch (input) {
                case "M":
                    // Mが入力されたらメインメニューに戻る
                    return new EngineerSelectionResult(NavigationResult.MAIN_MENU, null);
                case "B":
                    return new EngineerSelectionResult(NavigationResult.SEARCH_ENGINEER, null);
                default:
                    try {
                        int rowNumber = Integer.parseInt(input);
                        if (rowNumber <= 0 || rowNumber > engineerListSize) {
                            throw new IllegalArgumentException("入力された数値の範囲が、エンジニアの人数より多い、または0以下です");
                        }
                        Engineer selectedEngineer = engineers.get(rowNumber - 1);
                        if (forAssignment) {
                            return new EngineerSelectionResult(NavigationResult.PROJECT_DETAIL, selectedEngineer);
                        }
                        NavigationResult navigationResult = displayEngineerDetails(selectedEngineer, NavigationResult.ENGINEER_LIST);
                        if (navigationResult == NavigationResult.MAIN_MENU) {
                            return new EngineerSelectionResult(navigationResult, null);
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println("行番号(1～" + engineerListSize + "の整数、またはM/Bを入力してください");
                    }
            }
        }
    }
    private static void printEngineerList(List<Engineer> engineers) {
        for (int i=0; i<engineers.size(); i++) {
            Engineer engineer = engineers.get(i);
            System.out.print(i+1 + " : ");
            System.out.print(engineer.getName());
            System.out.println();
        }
    }
    private static EngineerSelectionResult searchEngineerByIdScreen(boolean forAssignment) {
        while(true) {
            System.out.println("エンジニアIDを入力してください。");
            System.out.println("通常メニュー: M-> メインメニュー / B-> エンジニア検索画面");
            String input = scanner.nextLine();
            switch(input) {
                case "M":
                    return  new EngineerSelectionResult(NavigationResult.MAIN_MENU, null);
                case "B":
                    return  new EngineerSelectionResult(NavigationResult.SEARCH_ENGINEER, null);
                default:
                    try {
                        int engineerId = Integer.parseInt(input);
                        Engineer engineer = engineerStore.getEngineer(engineerId);
                        if (engineer == null) {
                            throw new IllegalArgumentException("入力されたIDに該当するエンジニアがいません。");
                        }
                        if (forAssignment) {
                            return new EngineerSelectionResult(NavigationResult.PROJECT_DETAIL, engineer);
                        }
                        NavigationResult navigationResult = displayEngineerDetails(engineer, NavigationResult.SEARCH_ENGINEER);
                        if (navigationResult == NavigationResult.MAIN_MENU) {
                            return new EngineerSelectionResult(navigationResult, null);
                        }
                        break;

                    } catch (NumberFormatException e) {
                        // 整数に変換できない場合はループに戻る
                        System.out.println("入力できる範囲の整数を入力してください。");
                    } catch (IllegalArgumentException e) {
                        System.out.println("入力されたIDに該当するエンジニアがいません。");
                    }

            }
        }
    }
    private static EngineerSelectionResult searchEngineersBySkillAndAssignStatus(boolean forAssignment) {
        List<Engineer> engineers = engineerStore.getEngineers();
        List<Engineer> filteredEngineersBySkills = new ArrayList<>();

        System.out.println("スキルセット、参画状態を順番にお聞きします。");
        System.out.println("まずはスキルセットについて入力してください。");
        System.out.println("スキルを複数指定したい場合、カンマ区切りで入力してください。");
        System.out.println("スキルを指定しない場合、入力せずEnterを押してください。");
        System.out.println("通常メニュー: M-> メインメニュー / B-> エンジニア検索画面");
        String inputSkillsStr = scanner.nextLine();
        List<String> inputSkills = new ArrayList<>();
        List<String> skills = new ArrayList<>();
        switch (inputSkillsStr) {
            case "M":
                return new EngineerSelectionResult(NavigationResult.MAIN_MENU, null);
            case "B":
                return new EngineerSelectionResult(NavigationResult.SEARCH_ENGINEER, null);
            default:
                Collections.addAll(inputSkills, inputSkillsStr.split(","));
                if (!inputSkills.isEmpty()) {
                    for (String inputSkill : inputSkills) {
                        String skill = inputSkill.trim();
                        if (!skill.isEmpty()) {
                            skills.add(skill);
                        }
                    }
                    if (!skills.isEmpty()) {
                        StringBuilder skillsListByComma = new StringBuilder();
                        for (int i = 0; i < skills.size(); i++) {
                            skillsListByComma.append(skills.get(i));
                            if (i < skills.size() - 1) {
                                skillsListByComma.append(",");
                            }
                        }
                        System.out.println("スキルを指定しました: " + skillsListByComma);


                        for (Engineer engineer: engineers) {
                            if (assignService.isAvailableBySkills(engineer, skills)) {
                                filteredEngineersBySkills.add(engineer);
                            }
                        }
                    } else {
                        System.out.println("スキルを指定しません");
                    }
                }
            // 入力なし／カンマのみが入力されたらスキルを登録せず終了
            if (skills.isEmpty()) {
                filteredEngineersBySkills.addAll(engineers);
            }
        }
        List<Engineer> filteredEngineersByAssignedStatus;
        System.out.println("参画状態の検索方法を指定してください。");
        System.out.println("1：現在未参画 / 2: 日付指定未参画 / 3: 参画状態不問");
        System.out.println("通常メニュー: M-> メインメニュー / B-> エンジニア検索画面");
        while (true) {
            String assignedStatusInput = scanner.nextLine();
            switch (assignedStatusInput) {
                case "M":
                    return  new EngineerSelectionResult(NavigationResult.MAIN_MENU, null);
                case "B":
                    return  new EngineerSelectionResult(NavigationResult.SEARCH_ENGINEER, null);
                case "1":
                    /* 本日日付に参画情報があるエンジニアを除く */
                    filteredEngineersByAssignedStatus = filteredEngineersBySkills.stream().filter(engineer -> !assignService.isAssignedForDate(engineer, LocalDate.now())).toList();
                    break;
                case "2":
                    /* 対象期間に参画情報があるエンジニアを除く */
                    LocalDate startDate;
                    while (true) {
                        System.out.println("対象期間開始日を入力してください。(形式: yyyy-mm-dd)");
                        System.out.println("通常メニュー: M-> メインメニュー / B-> エンジニア検索画面");
                        String startDateInput = scanner.nextLine();
                        switch (startDateInput) {
                            case "M":
                                return  new EngineerSelectionResult(NavigationResult.MAIN_MENU, null);
                            case "B":
                                return  new EngineerSelectionResult(NavigationResult.SEARCH_ENGINEER, null);
                            default:
                                try {
                                    startDate = LocalDate.parse(startDateInput);
                                    break;
                                } catch (DateTimeParseException e) {
                                    System.out.println("日付を yyyy-MM-dd 形式で入力してください。");
                                    continue;
                                }
                        }
                        break;
                    }
                    LocalDate endDate;
                    while (true) {
                        System.out.println("対象期間終了日を入力してください。(形式: yyyy-MM-dd)");
                        System.out.println("通常メニュー: M-> メインメニュー / B-> エンジニア検索画面");
                        String endDateInput = scanner.nextLine();
                        switch (endDateInput) {
                            case "M":
                                return  new EngineerSelectionResult(NavigationResult.MAIN_MENU, null);
                            case "B":
                                return  new EngineerSelectionResult(NavigationResult.SEARCH_ENGINEER, null);
                            default:
                                try {
                                    endDate = LocalDate.parse(endDateInput);
                                    if (startDate.isAfter(endDate)) {
                                        throw new IllegalArgumentException("startDate>EndDateとなっています");
                                    }
                                    LocalDate finalStartDate = startDate;
                                    LocalDate finalEndDate = endDate;
                                    filteredEngineersByAssignedStatus = filteredEngineersBySkills.stream().filter(engineer -> assignService.isAvailableByPeriod(engineer, finalStartDate, finalEndDate)).toList();
                                    break;
                                } catch (DateTimeParseException e) {
                                    System.out.println("日付を yyyy-MM-dd 形式で入力してください。");
                                    continue;
                                } catch (IllegalArgumentException e) {
                                    System.out.println("期間開始日 <= 期間終了日となるように入力してください。");
                                    continue;
                                }
                        }
                        break;
                    }
                    break;
                case "3":
                    filteredEngineersByAssignedStatus = filteredEngineersBySkills;
                    break;
                default:
                    System.out.println("1 / 2 / 3 のいずれかを入力してください。");
                    continue;
            }
            System.out.println();
            System.out.println("検索結果を表示します。");
            return displayEngineerListScreen(filteredEngineersByAssignedStatus, forAssignment);
        }
    }
    private static NavigationResult displayEngineerDetails(Engineer engineer, NavigationResult backDestinationNavigation) {
        System.out.println("========================");
        System.out.println();
        System.out.println("=    エンジニア詳細画面　  =");
        System.out.println();
        System.out.println("========================");
        System.out.println();

        List<String> skills = engineer.getSkills();
        String skillsListByComma = skills.isEmpty() ? "なし" : String.join(", ", skills);

        System.out.println("========================");
        System.out.println("　　　　エンジニア情報");
        System.out.println("========================");
        System.out.println("エンジニアID: " + engineer.getId());
        System.out.println("エンジニア名: " + engineer.getName());
        System.out.println("単価　　　　: " + engineer.getPrice());
        System.out.println("スキル　　　: " + skillsListByComma);
        System.out.println("========================");
        System.out.println("　　　参画中案件情報");
        System.out.println("========================");
        List<Participation> participations =
                assignService.getEngineerParticipation(engineer).stream()
                        .sorted(Comparator.comparing(Participation::getStartDate))
                        .toList();
        if (participations.isEmpty()) {
            System.out.println("参画中の案件がありません");
        }
        participations.forEach(participation -> {
            Project project = participation.getProject();
            System.out.println("【 案件名: " + project.getName() + " 】");
            System.out.println("　　案件ID: " + project.getId());
            System.out.println("　　契約単価: " + participation.getContractPrice());
            System.out.println("　　開始日　: " + participation.getStartDate());
            System.out.println("　　終了日　: " + participation.getEndDate());
            System.out.println();
        });
        String backDestinationNavigationStr;
        switch (backDestinationNavigation){
            case ENGINEER_LIST -> backDestinationNavigationStr = "エンジニア一覧画面";
            case SEARCH_ENGINEER -> backDestinationNavigationStr = "ID検索画面";
            case REGISTER_ENGINEER -> backDestinationNavigationStr = "エンジニア登録画面";
            default -> backDestinationNavigationStr = "呼び出し元画面";
        }
        // 入力を受け付ける
        while (true) {
            // 使い方を表示
            System.out.println();
            System.out.println("***************************");
            System.out.println("通常メニュー: M-> メインメニュー / B-> " + backDestinationNavigationStr);
            System.out.println("***************************");
            System.out.println();

            String input = scanner.nextLine();
            switch (input) {
                case "M":
                    return NavigationResult.MAIN_MENU;
                case "B":
                    return backDestinationNavigation;
                default:
            }
        }
    }
    private static NavigationResult registerProject() {
        System.out.println("======== 案件登録画面 ========");
        System.out.println("案件名, 単価下限, 単価上限, 開始日, 終了日, スキルを順番に聞いていきます");
        System.out.println("まずは案件名を教えてください");
        // 案件名振り分け処理
        String projectName;
        while (true) {
            String projectNameInput = scanner.nextLine();
            switch (projectNameInput) {
                case "":
                    // エラーメッセージ(使い方を表示)
                    System.out.println();
                    System.out.println("***************************");
                    System.out.println(" 案件名を入力してください");
                    System.out.println("***************************");
                    System.out.println();
                    continue; // 無限ループ
                case "M":
                case "B":
                    return NavigationResult.MAIN_MENU;
                default:
                    projectName = projectNameInput;
                    break;
            }
            // 案件名が入力されたときだけループを抜ける
            break;
        }
        System.out.println("案件名が入力されました: " + projectName);
        // 単価振り分け処理
        int minPrice;
        while (true) {
            System.out.println("単価下限を教えてください(1以上の整数)");
            String minPriceInput = scanner.nextLine();
            if (Objects.equals(minPriceInput, "M") || Objects.equals(minPriceInput, "B")) {
                return NavigationResult.MAIN_MENU;
            }
            try {
                int inputNum = Integer.parseInt(minPriceInput);
                // 正の整数なら単価として処理する
                if (inputNum > 0) {
                    minPrice = inputNum;
                    break;
                }
                System.out.println("1以上の数値を入力してください");
                // 0ならループに戻る
            } catch (NumberFormatException e) {
                // 整数に変換できない場合はループに戻る
                System.out.println("入力できる範囲の整数を入力してください");
            }
        }
        System.out.println("単価下限が入力されました: " + minPrice + "です");
        // 単価振り分け処理
        int maxPrice;
        while (true) {
            System.out.println("単価上限を教えてください(1以上の整数)");
            String maxPriceInput = scanner.nextLine();
            if (Objects.equals(maxPriceInput, "M") || Objects.equals(maxPriceInput, "B")) {
                return NavigationResult.MAIN_MENU;
            }
            try {
                int inputNum = Integer.parseInt(maxPriceInput);
                // 正の整数でない
                if (inputNum <= 0) {
                    System.out.println("1以上の数値を入力してください");
                    throw new IllegalArgumentException("入力値が自然数でありません");
                }
                if (inputNum < minPrice) {
                    System.out.println("単価下限以上の数値を入力してください");
                    throw new IllegalArgumentException("入力値が単価下限未満です");
                }

                // 正の整数なら単価として処理する
                maxPrice = inputNum;
                break;
            } catch (NumberFormatException e) {
                // 整数に変換できない場合はループに戻る
                System.out.println("自然数を入力してください");
            } catch (IllegalArgumentException e) {
                System.out.println("単価下限 <= 単価上限となるように、自然数を入力してください");
            }
        }
        System.out.println("単価上限が入力されました: " + maxPrice + "です");

        // 開始日振り分け処理
        LocalDate startDate;
        while (true) {
            System.out.println("案件開始日を入力してください。(形式: yyyy-mm-dd)");            String startDateInput = scanner.nextLine();
            switch (startDateInput) {
                case "M":
                case "B":
                    return NavigationResult.MAIN_MENU;
                default:
                    try {
                        startDate = LocalDate.parse(startDateInput);
                        break;
                    } catch (DateTimeParseException e) {
                        System.out.println("日付を yyyy-MM-dd 形式で入力してください。");
                        continue;
                    }
            }
            break;
        }
        LocalDate endDate;
        while (true) {
            System.out.println("対象期間終了日を入力してください。(形式: yyyy-MM-dd)");
            String endDateInput = scanner.nextLine();
            switch (endDateInput) {
                case "M":
                case "B":
                    return NavigationResult.MAIN_MENU;
                default:
                    try {
                        endDate = LocalDate.parse(endDateInput);
                        if (startDate.isAfter(endDate)) {
                            throw new IllegalArgumentException("startDate>EndDateとなっています");
                        }
                        break;
                    } catch (DateTimeParseException e) {
                        System.out.println("日付を yyyy-MM-dd 形式で入力してください。");
                        continue;
                    } catch (IllegalArgumentException e) {
                        System.out.println("期間開始日 < 期間終了日となるように入力してください。");
                        continue;
                    }
            }
            break;
        }
        // スキル振り分け処理
        List<String> inputSkills = new ArrayList<>();
        List<String> skills = new ArrayList<>();
        System.out.println("スキルを教えてください(カンマ区切り)");
        System.out.println("スキルを登録しない場合は入力無しでOK");
        String skillsInputStr = scanner.nextLine();
        if (Objects.equals(skillsInputStr, "M") || Objects.equals(skillsInputStr, "B")) {
            System.out.println("メインメニューに戻ります");
            return NavigationResult.MAIN_MENU;
        }
        StringBuilder skillsListByComma = new StringBuilder();
        if (!Objects.equals(skillsInputStr, "")) {
            // スキルが入力されたたら配列にいれる
            Collections.addAll(inputSkills, skillsInputStr.split(","));
            if (!inputSkills.isEmpty()) {
                for (String inputSkill : inputSkills) {
                    String skill = inputSkill.trim();
                    if (!skill.isEmpty()) {
                        skills.add(skill);
                    }
                }
                if (!skills.isEmpty()) {
                    for (int i = 0; i < skills.size(); i++) {
                        skillsListByComma.append(skills.get(i));
                        if (i < skills.size() - 1) {
                            skillsListByComma.append(",");
                        }
                    }
                    System.out.println("スキルを登録しました: " + skillsListByComma);
                }
            }
        }
        if (skills.isEmpty()) {
            // 空文字、空白またはカンマのみの入力ならスキルを登録しない
            System.out.println("スキルを登録しません");
        }
        System.out.println("案件登録内容を受け取りました。");
        System.out.println("案件名: " + projectName);
        System.out.println("単価下限: " + minPrice);
        System.out.println("単価上限: " + maxPrice);
        System.out.println("開始日: " + startDate);
        System.out.println("終了日: " + endDate);
        System.out.println("スキル: "
                + (skills.isEmpty() ? "なし" : skillsListByComma));
        System.out.println("こちらの内容で登録してよろしいですか？");
        if (askForConfirmation()) {
            // 登録メイン処理
            // skillsはStringに変換して渡す
            Project project = projectStore.createProject(projectName, minPrice, maxPrice, startDate, endDate, skills.toArray(new String[0]));
            System.out.println("案件を登録しました。案件詳細画面に移動します");
            return displayProjectDetails(project, NavigationResult.PROJECT_LIST);
        } else {
            return NavigationResult.REGISTER_PROJECT;
        }
    }
    private static NavigationResult searchProjectScreen() {
        System.out.println("======== 案件検索画面 ========");
        while(true) {
            NavigationResult navigationResult;
            System.out.println("検索方法を指定してください。");
            System.out.println("1-> 特殊検索条件指定 / 2-> ID検索 / 3-> 全件表示");
            System.out.println("通常メニュー: M-> メインメニュー / B-> メインメニュー");
            String input = scanner.nextLine();
            switch (input) {
                case "1":
                    navigationResult = searchProjectsBySkillAndRecruitingStatus();
                    break;
                case "2":
                    navigationResult = searchProjectByIdScreen();
                    break;
                case "3":
                    navigationResult = displayProjectListScreen(projectStore.getProjects());
                    break;
                case "M":
                case "B":
                    // MかBが入力されたらメインメニューに戻る
                    return NavigationResult.MAIN_MENU;
                default:
                    System.out.println("1 / 2 / 3 のいずれかを入力してください。");
                    continue;
            }
            if (navigationResult != NavigationResult.SEARCH_PROJECT) {
                return navigationResult;
            }
        }
    }
    private static NavigationResult displayProjectListScreen(List<Project> projects) {
        System.out.println("======== 案件一覧画面 ========");
        final int projectListSize = projects.size();

        if (projectListSize == 0) {
            System.out.println("該当する案件が見つかりません");
            return NavigationResult.SEARCH_PROJECT;
        }
        System.out.println(projectListSize + "件見つかりました。");
        while(true) {
            System.out.println("閲覧したい案件の行番号を選択してください。");
            System.out.println("通常メニュー: M-> メインメニュー / B-> 案件検索画面");
            printProjectList(projects);
            String input = scanner.nextLine();
            switch (input) {
                case "M":
                    return NavigationResult.MAIN_MENU;
                case "B":
                    // MかBが入力されたらメインメニューに戻る
                    return NavigationResult.SEARCH_PROJECT;
                default:
                    try {
                        int rowNumber = Integer.parseInt(input);
                        if (rowNumber <= 0 || rowNumber > projectListSize) {
                            throw new IllegalArgumentException("入力された数値の範囲が、案件の人数より多い、または0以下です");
                        }
                        Project selectedProject = projects.get(rowNumber - 1);
                        NavigationResult navigationResult = displayProjectDetails(selectedProject, NavigationResult.PROJECT_LIST);
                        if (navigationResult != NavigationResult.PROJECT_LIST) {
                            return navigationResult;
                        }
                    } catch (IllegalArgumentException e) {
                        System.out.println("行番号(1～" + projectListSize + "の整数、またはM/Bを入力してください");
                    }
            }
        }
    }
    private static void printProjectList(List<Project> projects) {
        for (int i=0; i<projects.size(); i++) {
            Project project = projects.get(i);
            System.out.print(i+1 + " : ");
            System.out.print(project.getName());
            System.out.println();
        }
    }
    private static NavigationResult searchProjectByIdScreen() {
        while(true) {
            System.out.println("案件IDを入力してください。");
            System.out.println("通常メニュー: M-> メインメニュー / B-> 案件検索画面");
            String input = scanner.nextLine();
            switch(input) {
                case "M":
                    return NavigationResult.MAIN_MENU;
                case "B":
                    return NavigationResult.SEARCH_PROJECT;
                default:
                    try {
                        int projectId = Integer.parseInt(input);
                        Project project = projectStore.getProject(projectId);
                        if (project == null) {
                            throw new IllegalArgumentException("入力されたIDに該当する案件がありません。");
                        }
                        NavigationResult navigationResult =  displayProjectDetails(project, NavigationResult.SEARCH_PROJECT);
                        if (navigationResult == NavigationResult.MAIN_MENU) {
                            return navigationResult;
                        }
                        break;

                    } catch (NumberFormatException e) {
                        // 整数に変換できない場合はループに戻る
                        System.out.println("入力できる範囲の整数を入力してください。");
                    } catch (IllegalArgumentException e) {
                        System.out.println("入力されたIDに該当する案件がありません。");
                    }

            }
        }
    }
    private static NavigationResult searchProjectsBySkillAndRecruitingStatus() {
        List<Project> filteredProjectsBySkills;

        System.out.println("スキルセット、参画状態を順番にお聞きします。");
        System.out.println("まずはスキルセットについて入力してください。");
        System.out.println("スキルを複数指定したい場合、カンマ区切りで入力してください。");
        System.out.println("スキルを指定しない場合、入力せずEnterを押してください。");
        System.out.println("通常メニュー: M-> メインメニュー / B-> 案件検索画面");
        String inputSkillsStr = scanner.nextLine();
        List<String> inputSkills = new ArrayList<>();
        List<String> skills = new ArrayList<>();
        switch (inputSkillsStr) {
            case "M":
                return NavigationResult.MAIN_MENU;
            case "B":
                return NavigationResult.SEARCH_PROJECT;
            default:
                Collections.addAll(inputSkills, inputSkillsStr.split(","));
                if (!inputSkills.isEmpty()) {
                    for (String inputSkill : inputSkills) {
                        String skill = inputSkill.trim();
                        if (!skill.isEmpty()) {
                            skills.add(skill);
                        }
                    }
                    if (!skills.isEmpty()) {
                        StringBuilder skillsListByComma = new StringBuilder();
                        for (int i = 0; i < skills.size(); i++) {
                            skillsListByComma.append(skills.get(i));
                            if (i < skills.size() - 1) {
                                skillsListByComma.append(",");
                            }
                        }
                        System.out.println("スキルを指定しました: " + skillsListByComma);

                    } else {
                        System.out.println("スキルを指定しません");
                    }
                }
        }

        // ここでskillsを使ってProjectStoreからデータを引っこ抜く
        filteredProjectsBySkills = projectStore.getProjects().stream().filter(
            project ->
                    project.getSkills().containsAll(skills)
        ).toList();

        List<Project> filteredProjectsByAssignedStatus;
        System.out.println("募集ステータスについて指定してください。");
        System.out.println("1： 募集中 / 2: 募集状態不問");
        System.out.println("通常メニュー: M-> メインメニュー / B-> 案件検索画面");
        while (true) {
            String assignedStatusInput = scanner.nextLine();
            switch (assignedStatusInput) {
                case "M":
                    return NavigationResult.MAIN_MENU;
                case "B":
                    return NavigationResult.SEARCH_PROJECT;
                case "1":
                    /* 募集中の案件だけ取得する */
                    filteredProjectsByAssignedStatus = filteredProjectsBySkills.stream().filter(Project::isRecruiting).toList();
                    break;
                case "2":
                    /* 前の段階での検索結果を引き継ぐ */
                    filteredProjectsByAssignedStatus = filteredProjectsBySkills;
                    break;
                default:
                    continue;
            }
            System.out.println();
            System.out.println("検索結果を表示します。");
            return displayProjectListScreen(filteredProjectsByAssignedStatus);
        }
    }
    private static NavigationResult displayProjectDetails(Project project, NavigationResult backDestinationNavigation) {
        // 入力を受け付ける
        while (true) {
            System.out.println("========================");
            System.out.println();
            System.out.println("=    案件詳細画面　  =");
            System.out.println();
            System.out.println("========================");
            System.out.println();

            List<String> skills = project.getSkills();
            String skillsListByComma = skills.isEmpty() ? "なし" : String.join(", ", skills);

            System.out.println("========================");
            System.out.println("　　　　案件情報");
            System.out.println("========================");
            System.out.println("案件ID: " + project.getId());
            System.out.println("案件名: " + project.getName());
            System.out.println("開始日　　　　: " + project.getStartDate());
            System.out.println("終了日　　　　: " + project.getEndDate());
            System.out.println("単価下限　　　　: " + project.getMinPrice());
            System.out.println("単価上限　　　　: " + project.getMaxPrice());
            System.out.println("スキル　　　: " + skillsListByComma);
            System.out.println("ステータス　　　: " + (project.isRecruiting()? "募集中" : "募集終了"));
            System.out.println("========================");
            System.out.println("　　　参画中エンジニア情報");
            System.out.println("========================");
            List<Participation> participations =
                    assignService.getProjectParticipation(project).stream()
                            .sorted(Comparator.comparing(Participation::getStartDate))
                            .toList();
            if (participations.isEmpty()) {
                System.out.println("参画中のエンジニアがいません");
            }
            participations.forEach(participation -> {
                List<String> engineerSkills = participation.getEngineer().getSkills();
                String engineerSkillsListByComma = engineerSkills.isEmpty() ? "なし" : String.join(", ", engineerSkills);

                Engineer engineer = participation.getEngineer();
                System.out.println("【 エンジニア名: " + engineer.getName() + " 】");
                System.out.println("　 エンジニアID: " + engineer.getId());
                System.out.println("　　契約単価: " + participation.getContractPrice());
                System.out.println("　　開始日　: " + participation.getStartDate());
                System.out.println("　　終了日　: " + participation.getEndDate());
                System.out.println("　　スキル　: " + engineerSkillsListByComma);
                System.out.println();
            });
            String backDestinationNavigationStr;
            switch (backDestinationNavigation){
                case PROJECT_LIST -> backDestinationNavigationStr = "案件一覧画面";
                case SEARCH_PROJECT -> backDestinationNavigationStr = "ID検索画面";
                case REGISTER_PROJECT -> backDestinationNavigationStr = "案件登録画面";
                default -> backDestinationNavigationStr = "呼び出し元画面";
            }
            // 使い方を表示
            System.out.println();
            System.out.println("***************************");
            System.out.println("通常メニュー: M-> メインメニュー / B-> " + backDestinationNavigationStr);
            System.out.println("　　　　　 　 A-> アサイン登録");
            System.out.println("***************************");
            System.out.println();

            Engineer engineer;

            String input = scanner.nextLine();
            switch (input) {
                case "M":
                    return NavigationResult.MAIN_MENU;
                case "B":
                    return backDestinationNavigation;
                case "A":
                    EngineerSelectionResult engineerSelectionResult = searchEngineerScreen(true, NavigationResult.PROJECT_DETAIL);
                    if (engineerSelectionResult.navigationResult == NavigationResult.MAIN_MENU) {
                        return NavigationResult.MAIN_MENU;
                    }
                    engineer = engineerSelectionResult.engineer;
                    if (engineer != null) {
                        break;
                    }
                    // engineerがnull = 検索機能->Bで戻ってきたので、もう一度案件詳細画面を表示
                    continue;
                default:
                    System.out.println("M / B / A のいずれかを入力してください");
                    continue;
            }
            boolean canAssign = assignService.canAssign(engineer, project);
            boolean isAssigned = false;

            if (canAssign) {
                System.out.println("エンジニア名: " + engineer.getName());
                System.out.println("案件名: " + project.getName());

                System.out.println("アサイン処理を実施してよろしいですか？");

                if (askForConfirmation()) {
                    isAssigned = assignService.executeAssign(engineer, project);
                } else {
                    System.out.println("処理をキャンセルしました");
                }
            }
            if (!canAssign || !isAssigned) {
                System.out.println("アサイン条件を満たしていません");
            }
            // アサインが成功しても失敗しても、案件詳細に戻る
        }
    }
    private static boolean askForConfirmation() {
        while (true) {
            // 確認画面
            System.out.println();
            System.out.println("***************************");
            System.out.println("YまたはNを入力してください(Y: 登録する / N: 登録しない");
            System.out.println("***************************");
            System.out.println();

            String input = scanner.nextLine();
            switch (input) {
                case "Y":
                    // Yが入力されたらtrueを返す
                    return true;
                case "N":
                    System.out.println("登録をキャンセルしました");
                    // Nが入力されたらfalseを返す
                    return false;
                default:
            }
        }
    }
    private record EngineerSelectionResult(
            NavigationResult navigationResult,
            Engineer engineer) {
    }
}

