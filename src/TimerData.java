import java.util.Random;

/**
 * 꼬끼오 타이머의 시간 상태, 닭 세계관 낮/밤 사이클 및 랜덤 공부 응원 대사를 관리하는 클래스
 */
public class TimerData {

    public static final int MODE_NORMAL = 0;
    public static final int MODE_POMODORO = 1;

    public static final int CHAPTER_BIOLOGY = 0;
    public static final int CHAPTER_STUDY = 1;
    public static final int CHAPTER_GRADUATION = 2;
    public static final int CHAPTER_OFFICE = 3;
    public static final int CHAPTER_RESORT = 4;
    public static final int CHAPTER_LEGEND = 5;

    private static final int WORLD_CYCLE_SECONDS = 3600;

    private int mode;
    private int customHours;
    private int customMinutes;
    private int totalSeconds;
    private int remainSeconds;

    private int elapsedFocusSeconds;
    private int worldTimeSeconds;

    private boolean running;
    private boolean finished;
    private boolean resting;

    private int pomodoroSet;
    private int pomodoroTotalSets;
    private int pomodoroFocusMinutes;
    private int pomodoroRestMinutes;

    private Random random;
    private int currentDialoguePoolId;
    private int currentDialogueBucket;
    private int lastDialogueIndex;
    private String currentDialogue;

    public TimerData() {
        this.random = new Random();
        this.mode = MODE_NORMAL;
        this.customHours = 1;
        this.customMinutes = 0;
        this.pomodoroSet = 1;
        this.pomodoroTotalSets = 4;
        this.pomodoroFocusMinutes = 25;
        this.pomodoroRestMinutes = 5;
        this.elapsedFocusSeconds = 0;
        this.worldTimeSeconds = 0;
        this.lastDialogueIndex = -1;
        reset();
    }

    public int getMode() {
        return this.mode;
    }

    public void setMode(int mode) {
        this.mode = mode;
        reset();
    }

    public int getCustomHours() {
        return this.customHours;
    }

    public int getCustomMinutes() {
        return this.customMinutes;
    }

    public void setCustomTime(int hours, int minutes) {
        this.customHours = hours;
        this.customMinutes = minutes;
        if (this.customHours < 0) {
            this.customHours = 0;
        }
        if (this.customHours > 12) {
            this.customHours = 12;
        }
        if (this.customMinutes < 0) {
            this.customMinutes = 0;
        }
        if (this.customMinutes > 59) {
            this.customMinutes = 59;
        }
        if (this.customHours == 12) {
            this.customMinutes = 0;
        }
        if (this.customHours == 0 && this.customMinutes == 0) {
            this.customMinutes = 1;
        }
        if (this.mode == MODE_NORMAL) {
            reset();
        }
    }

    public void setPomodoroConfig(int focusMinutes, int restMinutes, int totalSets) {
        this.pomodoroFocusMinutes = focusMinutes;
        this.pomodoroRestMinutes = restMinutes;
        this.pomodoroTotalSets = totalSets;
        if (this.pomodoroFocusMinutes < 1) {
            this.pomodoroFocusMinutes = 1;
        }
        if (this.pomodoroRestMinutes < 1) {
            this.pomodoroRestMinutes = 1;
        }
        if (this.pomodoroTotalSets < 1) {
            this.pomodoroTotalSets = 1;
        }
        if (this.mode == MODE_POMODORO) {
            reset();
        }
    }

    public int getPomodoroFocusMinutes() {
        return this.pomodoroFocusMinutes;
    }

    public int getPomodoroRestMinutes() {
        return this.pomodoroRestMinutes;
    }

    public int getPomodoroSet() {
        return this.pomodoroSet;
    }

    public int getPomodoroTotalSets() {
        return this.pomodoroTotalSets;
    }

    public int getRemainSeconds() {
        return this.remainSeconds;
    }

    public int getTotalSeconds() {
        return this.totalSeconds;
    }

    public int getElapsedFocusSeconds() {
        return this.elapsedFocusSeconds;
    }

    public double getElapsedFocusMinutes() {
        return (double) this.elapsedFocusSeconds / 60.0;
    }

    public void setElapsedFocusSeconds(int seconds) {
        if (seconds < 0) {
            this.elapsedFocusSeconds = 0;
        } else {
            this.elapsedFocusSeconds = seconds;
        }
        if (this.worldTimeSeconds < this.elapsedFocusSeconds) {
            this.worldTimeSeconds = this.elapsedFocusSeconds;
        }
        this.currentDialogueBucket = -1;
    }

    public int getWorldTimeSeconds() {
        return this.worldTimeSeconds;
    }

    public void setWorldTimeSeconds(int seconds) {
        if (seconds < 0) {
            this.worldTimeSeconds = 0;
        } else {
            this.worldTimeSeconds = seconds;
        }
    }

    /**
     * 닭 세계관 기준 하루 위상(0.00=아침 -> 0.25=정오 -> 0.50=노을 -> 0.75=밤 -> 1.00)을 반환한다.
     */
    public double getWorldDayPhase() {
        int cyclePos = this.worldTimeSeconds % WORLD_CYCLE_SECONDS;
        if (cyclePos < 0) {
            cyclePos = 0;
        }
        return (double) cyclePos / (double) WORLD_CYCLE_SECONDS;
    }

    public boolean isRunning() {
        return this.running;
    }

    public void setRunning(boolean running) {
        this.running = running;
    }

    public boolean isFinished() {
        return this.finished;
    }

    public void setFinished(boolean finished) {
        this.finished = finished;
    }

    public boolean isResting() {
        return this.resting;
    }

    /**
     * 화면 연출상 휴식(수면) 상태인지 여부를 반환한다.
     * 뽀모도로 휴식 구간이거나, 일반 모드 진행 중 일시정지한 경우 true가 된다.
     */
    public boolean isVisualResting() {
        if (this.resting) {
            return true;
        }
        if (this.mode == MODE_NORMAL && !this.running && !this.finished && this.elapsedFocusSeconds > 0) {
            return true;
        }
        return false;
    }

    public void reset() {
        this.running = false;
        this.finished = false;
        this.resting = false;
        this.pomodoroSet = 1;
        this.elapsedFocusSeconds = 0;
        this.worldTimeSeconds = 0;
        this.currentDialoguePoolId = -1;
        this.currentDialogueBucket = -1;
        this.currentDialogue = "";

        if (this.mode == MODE_POMODORO) {
            this.totalSeconds = this.pomodoroFocusMinutes * 60;
        } else {
            int mins = this.customHours * 60 + this.customMinutes;
            if (mins < 1) {
                mins = 1;
            }
            this.totalSeconds = mins * 60;
        }
        this.remainSeconds = this.totalSeconds;
    }

    /**
     * 타이머를 1틱 진행하고 세계관 시간 및(집중 구간일 때) 누적 집중 시간을 갱신한다.
     *
     * @param fastMode 시연 배속 여부 (집중 90초/틱, 뽀모도로 휴식 10초/틱)
     * @return 이번 틱으로 남은 시간이 0이 되었는지 여부
     */
    public boolean tick(boolean fastMode) {
        if (!this.running || this.finished) {
            return false;
        }

        int step;
        if (!fastMode) {
            step = 1;
        } else if (this.resting) {
            step = 10;
        } else {
            step = 90;
        }

        int actualStep = Math.min(step, this.remainSeconds);
        this.remainSeconds = this.remainSeconds - actualStep;
        this.worldTimeSeconds = this.worldTimeSeconds + actualStep;
        if (!this.resting) {
            this.elapsedFocusSeconds = this.elapsedFocusSeconds + actualStep;
        }

        if (this.remainSeconds <= 0) {
            this.remainSeconds = 0;
            return true;
        }
        return false;
    }

    /**
     * 일시정지 중에도 닭 세계관의 낮/밤 시간만 부드럽게 흐르도록 갱신한다.
     * 남은 타이머 시간과 누적 집중 시간은 변경하지 않는다.
     */
    public void tickWorldTimeOnly(boolean fastMode) {
        int step = 1;
        if (fastMode) {
            step = 90;
        }
        this.worldTimeSeconds = this.worldTimeSeconds + step;
    }

    /**
     * 남은 시간이 0이 되었을 때 일반 모드 완료 또는 뽀모도로 단계 전환을 처리한다.
     *
     * @return 타이머 전체가 최종 완료되었으면 true, 다음 뽀모도로 단계로 이어지면 false
     */
    public boolean handlePhaseEnd() {
        if (this.mode == MODE_NORMAL) {
            this.finished = true;
            this.running = false;
            return true;
        }

        if (!this.resting) {
            if (this.pomodoroSet >= this.pomodoroTotalSets) {
                this.finished = true;
                this.running = false;
                return true;
            }
            this.resting = true;
            this.totalSeconds = this.pomodoroRestMinutes * 60;
            this.remainSeconds = this.totalSeconds;
            return false;
        } else {
            this.resting = false;
            this.pomodoroSet = this.pomodoroSet + 1;
            this.totalSeconds = this.pomodoroFocusMinutes * 60;
            this.remainSeconds = this.totalSeconds;
            return false;
        }
    }

    public int getPercent() {
        if (this.totalSeconds <= 0) {
            return 0;
        }
        int elapsed = this.totalSeconds - this.remainSeconds;
        int pct = (elapsed * 100) / this.totalSeconds;
        if (pct < 0) {
            return 0;
        }
        if (pct > 100) {
            return 100;
        }
        return pct;
    }

    public String getFormattedTime() {
        int h = this.remainSeconds / 3600;
        int m = (this.remainSeconds % 3600) / 60;
        int s = this.remainSeconds % 60;
        return String.format("%02d:%02d:%02d", h, m, s);
    }

    public String getFormattedElapsedFocus() {
        int h = this.elapsedFocusSeconds / 3600;
        int m = (this.elapsedFocusSeconds % 3600) / 60;
        return h + "시간 " + m + "분";
    }

    /**
     * 총 누적 집중 시간(0분~720분)에 따른 20단계 인생 성장 인덱스(0~19)를 반환한다.
     */
    public int getLifeStageIndex() {
        int s = this.elapsedFocusSeconds;

        if (this.finished) {
            if (s == 3600) {
                return 3;
            }
            if (s == 10800) {
                return 7;
            }
            if (s == 14400) {
                return 10;
            }
            if (s == 18000) {
                return 14;
            }
            if (s == 21600) {
                return 18;
            }
        }

        if (s < 900) {
            return 0;
        }
        if (s < 1800) {
            return 1;
        }
        if (s < 2700) {
            return 2;
        }
        if (s < 3600) {
            return 3;
        }
        if (s < 5400) {
            return 4;
        }
        if (s < 7200) {
            return 5;
        }
        if (s < 9000) {
            return 6;
        }
        if (s < 10800) {
            return 7;
        }
        if (s < 12000) {
            return 8;
        }
        if (s < 13200) {
            return 9;
        }
        if (s < 14400) {
            return 10;
        }
        if (s < 15300) {
            return 11;
        }
        if (s < 16200) {
            return 12;
        }
        if (s < 17100) {
            return 13;
        }
        if (s < 18000) {
            return 14;
        }
        if (s < 18900) {
            return 15;
        }
        if (s < 19800) {
            return 16;
        }
        if (s < 20700) {
            return 17;
        }
        if (s < 21600) {
            return 18;
        }
        return 19;
    }

    /**
     * 현재 챕터 인덱스(0~5)를 반환한다.
     */
    public int getChapterIndex() {
        int stage = getLifeStageIndex();
        if (stage <= 3) {
            return CHAPTER_BIOLOGY;
        }
        if (stage <= 7) {
            return CHAPTER_STUDY;
        }
        if (stage <= 10) {
            return CHAPTER_GRADUATION;
        }
        if (stage <= 14) {
            return CHAPTER_OFFICE;
        }
        if (stage <= 18) {
            return CHAPTER_RESORT;
        }
        return CHAPTER_LEGEND;
    }

    /**
     * 배경 장소(0=아늑한방, 1=공부방, 2=졸업식, 3=회사, 4=휴양지) 인덱스를 반환한다.
     */
    public int getLocationIndex() {
        int stage = getLifeStageIndex();
        if (stage <= 3) {
            return 0;
        }
        if (stage <= 7) {
            return 1;
        }
        if (stage <= 10) {
            return 2;
        }
        if (stage <= 14) {
            return 3;
        }
        return 4;
    }

    /**
     * 알 단계(0~15분) 내부의 금 간 정도(0~3)를 반환한다.
     */
    public int getEggCrackLevel() {
        if (this.elapsedFocusSeconds < 225) {
            return 0;
        }
        if (this.elapsedFocusSeconds < 450) {
            return 1;
        }
        if (this.elapsedFocusSeconds < 675) {
            return 2;
        }
        return 3;
    }

    /**
     * 공부방 단계(60~180분, stage 4~7) 동안 15분마다 책상 위에 1권씩 추가되는 책 개수(0~8권)를 반환한다.
     */
    public int getStudyBookCount() {
        int stage = getLifeStageIndex();
        if (stage < 4 || stage > 7) {
            return 0;
        }
        int extraSeconds = this.elapsedFocusSeconds - 3600;
        if (extraSeconds < 0) {
            extraSeconds = 0;
        }
        int count = 1 + (extraSeconds / 900);
        if (count > 8) {
            return 8;
        }
        return count;
    }

    /**
     * 휴양지 챕터(5~12시간)의 3D 금괴 개수를 반환한다.
     * 300분(stage 15) 슈퍼카 도착 이후 315분(5개)->330분(10개)->345분(15개)->360~720분(최대 46개)으로 누적된다.
     */
    public int getGoldBarCount() {
        int stage = getLifeStageIndex();
        if (stage < 16) {
            return 0;
        }
        if (stage == 16) {
            return 5;
        }
        if (stage == 17) {
            return 10;
        }
        if (stage == 18) {
            return 15;
        }
        int extraSeconds = this.elapsedFocusSeconds - 21600;
        if (extraSeconds < 0) {
            extraSeconds = 0;
        }
        int extraBars = (extraSeconds * 31) / 21600;
        int totalBars = 15 + extraBars;
        if (totalBars > 46) {
            return 46;
        }
        return totalBars;
    }

    private static final String[] EARLY_LINES = {
        "시작이 반이야, 같이 해보자.",
        "딱 지금처럼만 집중해보자.",
        "하나씩 차근차근 해나가면 돼.",
        "조급해하지 말고 내 속도로 가자.",
        "지금 이 순간에 집중해보자.",
        "작은 시작이 큰 차이를 만들어.",
        "핸드폰은 잠시 두고 앞만 보자.",
        "슬슬 흐름이 잡히고 있어!",
        "잘하고 있어, 그대로 이어가자.",
        "막혀도 괜찮아, 천천히 뜯어보자.",
        "한 줄씩 제대로 이해해보자.",
        "벌써 꽤 집중했네, 멋지다."
    };

    private static final String[] MID_LINES = {
        "오늘의 공부가 다 네 실력이 돼.",
        "집중하는 이 시간이 제일 값져.",
        "어려운 부분도 끝까지 읽어보자.",
        "한 번 더 정리하면 완전히 네 거야.",
        "공부한 만큼 쌓인다!",
        "포기하지 않은 만큼 분명 성장해.",
        "지금의 노력이 내일을 바꿔줄 거야.",
        "헷갈리는 건 꼭 짚고 넘어가자.",
        "꾸준함이 제일 무서운 실력이야.",
        "지칠 땐 허리 한 번 쭉 펴자.",
        "네가 쌓은 시간은 절대 안 도망가.",
        "지금 페이스 진짜 좋다, 그대로 가자.",
        "조금만 더 파고들어 보자.",
        "마지막까지 꼼꼼하게 챙겨보자.",
        "집중력 최고네, 나도 응원할게.",
        "차곡차곡 쌓이는 게 느껴지지?"
    };

    private static final String[] DEEP_LINES = {
        "묵묵히 해낸 시간이 결국 답이야.",
        "매일의 집중이 큰 결과를 만들어.",
        "지치지 말고 네 페이스 유지하자.",
        "끝까지 버티는 사람이 이기는 거야.",
        "노력은 절대 배신하지 않아.",
        "공부한 만큼 쌓인다!",
        "흔들리지 말고 지금 집중 이어가자.",
        "여기까지 온 것만으로도 대단해.",
        "숨 한 번 고르고 다시 몰입해보자.",
        "네 목표에 한 걸음 더 가까워졌어.",
        "깊게 몰입할수록 더 오래 기억나.",
        "끝이 보일 때까지 같이 가보자.",
        "오늘 진짜 열심히 달리고 있네!",
        "조금 힘들어도 이 고비만 넘기자.",
        "스스로한테 부끄럽지 않게 해보자.",
        "마지막까지 후회 없이 가보자!"
    };

    /**
     * 휴식 중에는 조용히 쉬고(빈 문자열), 집중 중에는 5분마다 랜덤 공부 응원 대사를 반환한다.
     */
    public String getStageDialogue() {
        if (isVisualResting()) {
            return "";
        }
        if (this.finished && this.elapsedFocusSeconds >= 43200) {
            return "12시간 완주! 진짜 멋지다!";
        }
        if (this.finished) {
            return "목표 달성! 오늘 진짜 고생했어.";
        }

        int stage = getLifeStageIndex();
        if (stage == 0) {
            return "...";
        }
        int poolId;
        String[] pool;
        if (stage <= 3) {
            poolId = 0;
            pool = EARLY_LINES;
        } else if (stage <= 10) {
            poolId = 1;
            pool = MID_LINES;
        } else {
            poolId = 2;
            pool = DEEP_LINES;
        }

        int bucket = this.elapsedFocusSeconds / 300;
        if (bucket < 0) {
            bucket = 0;
        }

        boolean needPick = (poolId != this.currentDialoguePoolId)
                || (bucket != this.currentDialogueBucket)
                || (this.currentDialogue == null)
                || (this.currentDialogue.length() == 0);
        if (needPick) {
            int idx = this.random.nextInt(pool.length);
            if (poolId == this.currentDialoguePoolId && pool.length > 1 && idx == this.lastDialogueIndex) {
                idx = (idx + 1) % pool.length;
            }
            this.currentDialoguePoolId = poolId;
            this.currentDialogueBucket = bucket;
            this.lastDialogueIndex = idx;
            this.currentDialogue = pool[idx];
        }
        return this.currentDialogue;
    }
}
