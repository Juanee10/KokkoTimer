import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.util.ArrayList;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.JSpinner;
import javax.swing.SpinnerNumberModel;
import javax.swing.SwingUtilities;
import javax.swing.Timer;
import javax.swing.event.ChangeEvent;
import javax.swing.event.ChangeListener;

/**
 * 꼬끼오 타이머 메인 프레임 (0분~12시간 단계별 인생 성장 스토리)
 */
public class MainApp extends JFrame {

    private static final String CARD_NORMAL = "NORMAL";
    private static final String CARD_POMODORO = "POMODORO";

    private TimerData data;
    private PetStage eggStage;
    private PetStage chickStage;
    private PetStage roosterStage;

    private int animTick;
    private int animSubCounter;
    private int fastSubCounter;
    private int secondCounter;
    private int lastChapter;
    private int lastLocation;
    private int lastRenderedStage;
    private int lastRenderedBooks;
    private int lastRenderedGold;
    private SceneTransition transition;
    private boolean updatingControls;
    private boolean miniMode;

    private JPanel rootPanel;
    private JPanel topSettingsWrapper;
    private JPanel normalCardPanel;
    private JPanel pomodoroCardPanel;
    private JPanel settingsCardPanel;
    private CardLayout settingsCardLayout;

    private JComboBox<String> modeCombo;
    private JSpinner hourSpinner;
    private JSpinner minuteSpinner;
    private JSpinner pomoFocusSpinner;
    private JSpinner pomoRestSpinner;
    private JSpinner pomoSetSpinner;

    private PixelUI.PixelLabel chapterLabel;
    private StageCanvas stageCanvas;
    private PixelProgressBar progressBar;
    private PixelClockLabel clockLabel;

    private PixelButton startButton;
    private PixelButton resetButton;
    private PixelButton miniButton;
    private PixelUI.PixelCheckBox fastCheckBox;
    private ArrayList<PixelButton> presetButtons;

    private Timer swingTimer;

    public MainApp() {
        this.data = new TimerData();
        this.eggStage = new PetStage.EggStage();
        this.chickStage = new PetStage.ChickStage();
        this.roosterStage = new PetStage.RoosterStage();
        this.presetButtons = new ArrayList<PixelButton>();

        this.animTick = 0;
        this.animSubCounter = 0;
        this.fastSubCounter = 0;
        this.secondCounter = 0;
        this.transition = new SceneTransition();
        resetTrackingAndTransition();
        this.updatingControls = false;
        this.miniMode = false;

        initFrame();
        initComponents();
        bindEvents();
        initTimer();
        refreshView();
    }

    private void initFrame() {
        setTitle("꼬끼오 타이머");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        getContentPane().setBackground(PixelTheme.PARCHMENT);
    }

    private void initComponents() {
        this.rootPanel = new JPanel();
        this.rootPanel.setLayout(new BoxLayout(this.rootPanel, BoxLayout.Y_AXIS));
        this.rootPanel.setBackground(PixelTheme.PARCHMENT);
        this.rootPanel.setBorder(BorderFactory.createEmptyBorder(10, 14, 12, 14));

        this.topSettingsWrapper = new JPanel();
        this.topSettingsWrapper.setLayout(new BoxLayout(this.topSettingsWrapper, BoxLayout.Y_AXIS));
        this.topSettingsWrapper.setBackground(PixelTheme.PARCHMENT);

        // 모드 선택 줄
        JPanel modeRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        modeRow.setBackground(PixelTheme.PARCHMENT);
        modeRow.add(PixelUI.createLabel("모드 선택 :", Font.BOLD, 13, 0));

        String[] modes = {"일반 목표 타이머", "뽀모도로 타이머"};
        this.modeCombo = new JComboBox<String>(modes);
        PixelUI.styleComboBox(this.modeCombo);
        this.modeCombo.setPreferredSize(new Dimension(150, 28));
        modeRow.add(this.modeCombo);
        this.topSettingsWrapper.add(modeRow);

        // 일반 / 뽀모도로 카드 레이아웃
        this.settingsCardLayout = new CardLayout();
        this.settingsCardPanel = new JPanel(this.settingsCardLayout);
        this.settingsCardPanel.setBackground(PixelTheme.PARCHMENT);

        buildNormalSettingsPanel();
        buildPomodoroSettingsPanel();

        this.settingsCardPanel.add(this.normalCardPanel, CARD_NORMAL);
        this.settingsCardPanel.add(this.pomodoroCardPanel, CARD_POMODORO);
        this.topSettingsWrapper.add(this.settingsCardPanel);

        // 현재 성장 챕터 및 휴식 상태 표시줄
        JPanel chapterRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        chapterRow.setBackground(PixelTheme.PARCHMENT);
        this.chapterLabel = PixelUI.createLabel("", Font.BOLD, 12, 0);
        chapterRow.add(this.chapterLabel);

        // 중앙 도트 그래픽 무대
        this.stageCanvas = new StageCanvas();
        this.stageCanvas.setPreferredSize(new Dimension(432, 264));
        this.stageCanvas.setMaximumSize(new Dimension(432, 264));

        // 픽셀 진행 게이지
        this.progressBar = new PixelProgressBar();
        this.progressBar.setPreferredSize(new Dimension(420, 18));
        this.progressBar.setMaximumSize(new Dimension(420, 18));

        // 픽셀 디지털 시계
        JPanel clockRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 4));
        clockRow.setBackground(PixelTheme.PARCHMENT);
        this.clockLabel = new PixelClockLabel("01:00:00");
        this.clockLabel.setPixelUnit(4);
        clockRow.add(this.clockLabel);

        // 하단 제어 버튼 줄
        JPanel controlRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 8, 2));
        controlRow.setBackground(PixelTheme.PARCHMENT);

        this.startButton = new PixelButton("시작", new Color(246, 198, 72));
        this.resetButton = new PixelButton("초기화", PixelTheme.PARCHMENT_LIGHT);
        this.miniButton = new PixelButton("소형 모드", new Color(152, 206, 236));
        this.fastCheckBox = new PixelUI.PixelCheckBox("시연 배속");
        this.fastCheckBox.setFont(PixelTheme.getPixelFont(Font.BOLD, 12));

        controlRow.add(this.startButton);
        controlRow.add(this.resetButton);
        controlRow.add(this.miniButton);
        controlRow.add(this.fastCheckBox);

        this.rootPanel.add(this.topSettingsWrapper);
        this.rootPanel.add(Box.createVerticalStrut(2));
        this.rootPanel.add(chapterRow);
        this.rootPanel.add(this.stageCanvas);
        this.rootPanel.add(Box.createVerticalStrut(8));
        this.rootPanel.add(this.progressBar);
        this.rootPanel.add(Box.createVerticalStrut(4));
        this.rootPanel.add(clockRow);
        this.rootPanel.add(Box.createVerticalStrut(4));
        this.rootPanel.add(controlRow);

        setContentPane(this.rootPanel);
        pack();
        setLocationRelativeTo(null);
    }

    private void buildNormalSettingsPanel() {
        this.normalCardPanel = new JPanel();
        this.normalCardPanel.setLayout(new BoxLayout(this.normalCardPanel, BoxLayout.Y_AXIS));
        this.normalCardPanel.setBackground(PixelTheme.PARCHMENT);

        JPanel timeRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 2));
        timeRow.setBackground(PixelTheme.PARCHMENT);
        timeRow.add(PixelUI.createLabel("목표 시간 :", Font.BOLD, 12, 0));

        this.hourSpinner = new JSpinner(new SpinnerNumberModel(1, 0, 12, 1));
        PixelUI.styleSpinner(this.hourSpinner);
        this.hourSpinner.setPreferredSize(new Dimension(54, 26));
        timeRow.add(this.hourSpinner);
        timeRow.add(PixelUI.createLabel("시간", Font.BOLD, 12, 0));

        this.minuteSpinner = new JSpinner(new SpinnerNumberModel(0, 0, 59, 5));
        PixelUI.styleSpinner(this.minuteSpinner);
        this.minuteSpinner.setPreferredSize(new Dimension(54, 26));
        timeRow.add(this.minuteSpinner);
        timeRow.add(PixelUI.createLabel("분", Font.BOLD, 12, 0));

        JPanel presetRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 3));
        presetRow.setBackground(PixelTheme.PARCHMENT);
        presetRow.add(PixelUI.createLabel("빠른 설정 :", Font.BOLD, 12, 0));

        addNormalPresetButton(presetRow, "30분", 0, 30);
        addNormalPresetButton(presetRow, "1시간", 1, 0);
        addNormalPresetButton(presetRow, "3시간", 3, 0);
        addNormalPresetButton(presetRow, "6시간", 6, 0);
        addNormalPresetButton(presetRow, "12시간", 12, 0);

        this.normalCardPanel.add(timeRow);
        this.normalCardPanel.add(presetRow);
    }

    private void addNormalPresetButton(JPanel parent, String title, final int h, final int m) {
        PixelButton btn = new PixelButton(title, PixelTheme.PARCHMENT_LIGHT);
        btn.setFont(PixelTheme.getPixelFont(Font.BOLD, 11));
        btn.setPreferredSize(new Dimension(56, 26));
        btn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyNormalCustomTime(h, m);
            }
        });
        this.presetButtons.add(btn);
        parent.add(btn);
    }

    private void buildPomodoroSettingsPanel() {
        this.pomodoroCardPanel = new JPanel();
        this.pomodoroCardPanel.setLayout(new BoxLayout(this.pomodoroCardPanel, BoxLayout.Y_AXIS));
        this.pomodoroCardPanel.setBackground(PixelTheme.PARCHMENT);

        JPanel spinnerRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 5, 2));
        spinnerRow.setBackground(PixelTheme.PARCHMENT);

        spinnerRow.add(PixelUI.createLabel("집중 :", Font.BOLD, 12, 0));
        this.pomoFocusSpinner = new JSpinner(new SpinnerNumberModel(25, 1, 120, 5));
        PixelUI.styleSpinner(this.pomoFocusSpinner);
        this.pomoFocusSpinner.setPreferredSize(new Dimension(52, 26));
        spinnerRow.add(this.pomoFocusSpinner);
        spinnerRow.add(PixelUI.createLabel("분", Font.BOLD, 12, 0));

        spinnerRow.add(PixelUI.createLabel("휴식 :", Font.BOLD, 12, 0));
        this.pomoRestSpinner = new JSpinner(new SpinnerNumberModel(5, 1, 60, 1));
        PixelUI.styleSpinner(this.pomoRestSpinner);
        this.pomoRestSpinner.setPreferredSize(new Dimension(50, 26));
        spinnerRow.add(this.pomoRestSpinner);
        spinnerRow.add(PixelUI.createLabel("분", Font.BOLD, 12, 0));

        spinnerRow.add(PixelUI.createLabel("세트 :", Font.BOLD, 12, 0));
        this.pomoSetSpinner = new JSpinner(new SpinnerNumberModel(4, 1, 24, 1));
        PixelUI.styleSpinner(this.pomoSetSpinner);
        this.pomoSetSpinner.setPreferredSize(new Dimension(48, 26));
        spinnerRow.add(this.pomoSetSpinner);
        spinnerRow.add(PixelUI.createLabel("회", Font.BOLD, 12, 0));

        JPanel presetRow = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 3));
        presetRow.setBackground(PixelTheme.PARCHMENT);
        presetRow.add(PixelUI.createLabel("세트 추천 :", Font.BOLD, 12, 0));
        addPomoPresetButton(presetRow, "25분/5분 x4", 25, 5, 4);
        addPomoPresetButton(presetRow, "50분/10분 x6", 50, 10, 6);
        addPomoPresetButton(presetRow, "60분/10분 x12", 60, 10, 12);

        this.pomodoroCardPanel.add(spinnerRow);
        this.pomodoroCardPanel.add(presetRow);
    }

    private void addPomoPresetButton(JPanel parent, String title,
            final int focusM, final int restM, final int sets) {
        PixelButton btn = new PixelButton(title, PixelTheme.PARCHMENT_LIGHT);
        btn.setFont(PixelTheme.getPixelFont(Font.BOLD, 11));
        btn.setPreferredSize(new Dimension(108, 26));
        btn.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                applyPomodoroConfig(focusM, restM, sets);
            }
        });
        this.presetButtons.add(btn);
        parent.add(btn);
    }

    private void bindEvents() {
        this.modeCombo.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (updatingControls) {
                    return;
                }
                int idx = modeCombo.getSelectedIndex();
                if (idx == 1) {
                    data.setMode(TimerData.MODE_POMODORO);
                    settingsCardLayout.show(settingsCardPanel, CARD_POMODORO);
                } else {
                    data.setMode(TimerData.MODE_NORMAL);
                    settingsCardLayout.show(settingsCardPanel, CARD_NORMAL);
                }
                resetTrackingAndTransition();
                refreshView();
            }
        });

        ChangeListener normalSpinnerListener = new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (updatingControls) {
                    return;
                }
                int h = ((Integer) hourSpinner.getValue()).intValue();
                int m = ((Integer) minuteSpinner.getValue()).intValue();
                if (h == 12 && m > 0) {
                    m = 0;
                    updatingControls = true;
                    minuteSpinner.setValue(Integer.valueOf(0));
                    updatingControls = false;
                }
                data.setCustomTime(h, m);
                resetTrackingAndTransition();
                refreshView();
            }
        };
        this.hourSpinner.addChangeListener(normalSpinnerListener);
        this.minuteSpinner.addChangeListener(normalSpinnerListener);

        ChangeListener pomoSpinnerListener = new ChangeListener() {
            @Override
            public void stateChanged(ChangeEvent e) {
                if (updatingControls) {
                    return;
                }
                int f = ((Integer) pomoFocusSpinner.getValue()).intValue();
                int r = ((Integer) pomoRestSpinner.getValue()).intValue();
                int s = ((Integer) pomoSetSpinner.getValue()).intValue();
                data.setPomodoroConfig(f, r, s);
                resetTrackingAndTransition();
                refreshView();
            }
        };
        this.pomoFocusSpinner.addChangeListener(pomoSpinnerListener);
        this.pomoRestSpinner.addChangeListener(pomoSpinnerListener);
        this.pomoSetSpinner.addChangeListener(pomoSpinnerListener);

        this.startButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                if (data.isFinished()) {
                    data.reset();
                    data.setRunning(true);
                    resetTrackingAndTransition();
                } else {
                    if (data.isRunning()) {
                        data.setRunning(false);
                    } else {
                        data.setRunning(true);
                    }
                }
                refreshView();
            }
        });

        this.resetButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                data.reset();
                resetTrackingAndTransition();
                refreshView();
            }
        });

        this.miniButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                toggleMiniMode();
            }
        });

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                if (swingTimer != null) {
                    swingTimer.stop();
                }
            }
        });
    }

    @Override
    public void dispose() {
        if (this.swingTimer != null) {
            this.swingTimer.stop();
        }
        super.dispose();
    }

    private void applyNormalCustomTime(int h, int m) {
        this.updatingControls = true;
        this.hourSpinner.setValue(Integer.valueOf(h));
        this.minuteSpinner.setValue(Integer.valueOf(m));
        this.updatingControls = false;
        this.data.setCustomTime(h, m);
        resetTrackingAndTransition();
        refreshView();
    }

    private void applyPomodoroConfig(int focusM, int restM, int sets) {
        this.updatingControls = true;
        this.pomoFocusSpinner.setValue(Integer.valueOf(focusM));
        this.pomoRestSpinner.setValue(Integer.valueOf(restM));
        this.pomoSetSpinner.setValue(Integer.valueOf(sets));
        this.updatingControls = false;
        this.data.setPomodoroConfig(focusM, restM, sets);
        resetTrackingAndTransition();
        refreshView();
    }

    private void resetTrackingAndTransition() {
        if (this.transition != null) {
            this.transition.cancel();
        }
        this.fastSubCounter = 0;
        this.secondCounter = 0;
        this.lastChapter = this.data.getChapterIndex();
        this.lastLocation = this.data.getLocationIndex();
        this.lastRenderedStage = this.data.getLifeStageIndex();
        this.lastRenderedBooks = this.data.getStudyBookCount();
        this.lastRenderedGold = this.data.getGoldBarCount();
    }

    private void toggleMiniMode() {
        this.miniMode = !this.miniMode;
        if (this.miniMode) {
            this.topSettingsWrapper.setVisible(false);
            this.chapterLabel.setVisible(false);
            this.resetButton.setVisible(false);
            this.stageCanvas.setPreferredSize(new Dimension(252, 168));
            this.stageCanvas.setMaximumSize(new Dimension(252, 168));
            this.progressBar.setPreferredSize(new Dimension(240, 14));
            this.progressBar.setMaximumSize(new Dimension(240, 14));
            this.clockLabel.setPixelUnit(3);
            this.miniButton.setText("전체 모드");
            setAlwaysOnTop(true);
        } else {
            this.topSettingsWrapper.setVisible(true);
            this.chapterLabel.setVisible(true);
            this.resetButton.setVisible(true);
            this.stageCanvas.setPreferredSize(new Dimension(432, 264));
            this.stageCanvas.setMaximumSize(new Dimension(432, 264));
            this.progressBar.setPreferredSize(new Dimension(420, 18));
            this.progressBar.setMaximumSize(new Dimension(420, 18));
            this.clockLabel.setPixelUnit(4);
            this.miniButton.setText("소형 모드");
            setAlwaysOnTop(false);
        }
        this.rootPanel.revalidate();
        pack();
        refreshView();
    }

    private void initTimer() {
        // 50ms(20 FPS) 간격으로 장면 전환 컷씬, 200ms 기본 애니메이션, 타이머 틱을 처리
        this.swingTimer = new Timer(50, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                animSubCounter = animSubCounter + 1;
                if (animSubCounter >= 4) {
                    animSubCounter = 0;
                    animTick = animTick + 1;
                }

                if (transition.isActive()) {
                    transition.advanceFrame();
                }

                boolean fastMode = fastCheckBox.isSelected();
                if (data.isRunning() && !data.isFinished()) {
                    if (fastMode) {
                        if (!transition.isActive()) {
                            fastSubCounter = fastSubCounter + 1;
                            if (fastSubCounter >= 2) {
                                fastSubCounter = 0;
                                processTimeTick(true);
                            }
                        }
                    } else {
                        secondCounter = secondCounter + 1;
                        if (secondCounter >= 20) {
                            secondCounter = 0;
                            processTimeTick(false);
                        }
                    }
                } else if (!data.isFinished()
                        && (data.getElapsedFocusSeconds() > 0
                                || data.getRemainSeconds() < data.getTotalSeconds()
                                || data.isResting())) {
                    if (fastMode) {
                        fastSubCounter = fastSubCounter + 1;
                        if (fastSubCounter >= 2) {
                            fastSubCounter = 0;
                            data.tickWorldTimeOnly(true);
                        }
                    } else {
                        secondCounter = secondCounter + 1;
                        if (secondCounter >= 20) {
                            secondCounter = 0;
                            data.tickWorldTimeOnly(false);
                        }
                    }
                }
                stageCanvas.repaint();
            }
        });
        this.swingTimer.start();
    }

    private void processTimeTick(boolean fastMode) {
        int prevLocation = this.lastLocation;
        int prevStage = this.lastRenderedStage;
        int prevBooks = this.lastRenderedBooks;
        int prevGold = this.lastRenderedGold;

        boolean reachedZero = this.data.tick(fastMode);
        if (reachedZero) {
            boolean allDone = this.data.handlePhaseEnd();
            if (allDone) {
                SoundPlayer.playKokkoSound();
            } else {
                SoundPlayer.playPhaseSound();
            }
        }

        int newChapter = this.data.getChapterIndex();
        if (newChapter != this.lastChapter) {
            this.lastChapter = newChapter;
            if (!reachedZero) {
                SoundPlayer.playPhaseSound();
            }
        }

        int newLocation = this.data.getLocationIndex();
        int newStage = this.data.getLifeStageIndex();
        int newBooks = this.data.getStudyBookCount();
        int newGold = this.data.getGoldBarCount();

        if (newLocation > prevLocation) {
            this.transition.start(prevLocation, newLocation, prevStage, newStage,
                    prevBooks, newBooks, prevGold, newGold);
        }

        this.lastLocation = newLocation;
        this.lastRenderedStage = newStage;
        this.lastRenderedBooks = newBooks;
        this.lastRenderedGold = newGold;
        refreshView();
    }

    /**
     * 현재 데이터 상태를 화면 위젯 전반(진행 게이지 색상, 상태바, 시계, 버튼)에 동기화한다.
     */
    public void refreshView() {
        this.updatingControls = true;
        if (this.data.getMode() == TimerData.MODE_POMODORO) {
            if (this.modeCombo.getSelectedIndex() != 1) {
                this.modeCombo.setSelectedIndex(1);
            }
            if (((Integer) this.pomoFocusSpinner.getValue()).intValue() != this.data.getPomodoroFocusMinutes()) {
                this.pomoFocusSpinner.setValue(Integer.valueOf(this.data.getPomodoroFocusMinutes()));
            }
            if (((Integer) this.pomoRestSpinner.getValue()).intValue() != this.data.getPomodoroRestMinutes()) {
                this.pomoRestSpinner.setValue(Integer.valueOf(this.data.getPomodoroRestMinutes()));
            }
            if (((Integer) this.pomoSetSpinner.getValue()).intValue() != this.data.getPomodoroTotalSets()) {
                this.pomoSetSpinner.setValue(Integer.valueOf(this.data.getPomodoroTotalSets()));
            }
            this.settingsCardLayout.show(this.settingsCardPanel, CARD_POMODORO);
        } else {
            if (this.modeCombo.getSelectedIndex() != 0) {
                this.modeCombo.setSelectedIndex(0);
            }
            if (((Integer) this.hourSpinner.getValue()).intValue() != this.data.getCustomHours()) {
                this.hourSpinner.setValue(Integer.valueOf(this.data.getCustomHours()));
            }
            if (((Integer) this.minuteSpinner.getValue()).intValue() != this.data.getCustomMinutes()) {
                this.minuteSpinner.setValue(Integer.valueOf(this.data.getCustomMinutes()));
            }
            this.settingsCardLayout.show(this.settingsCardPanel, CARD_NORMAL);
        }
        this.updatingControls = false;

        this.clockLabel.setText(this.data.getFormattedTime());
        this.progressBar.setValue(this.data.getPercent());

        if (this.data.isResting()) {
            this.progressBar.setBarColors(
                    new Color(82, 192, 174),
                    new Color(152, 232, 218),
                    new Color(196, 224, 218));
            this.chapterLabel.setForeground(new Color(22, 114, 102));
        } else {
            this.progressBar.setBarColors(
                    new Color(240, 175, 65),
                    new Color(255, 220, 120),
                    PixelTheme.PARCHMENT_DARK);
            this.chapterLabel.setForeground(PixelTheme.TEXT_DARK);
        }

        String statusText;
        if (this.data.getMode() == TimerData.MODE_POMODORO) {
            if (this.data.isResting()) {
                statusText = "[휴식 " + this.data.getPomodoroSet()
                        + "/" + this.data.getPomodoroTotalSets() + "세트]  누적 집중 : "
                        + this.data.getFormattedElapsedFocus();
            } else {
                statusText = "[집중 " + this.data.getPomodoroSet()
                        + "/" + this.data.getPomodoroTotalSets() + "세트]  누적 집중 : "
                        + this.data.getFormattedElapsedFocus();
            }
        } else {
            if (this.data.isFinished()) {
                statusText = "목표 완료!  누적 집중 : " + this.data.getFormattedElapsedFocus();
            } else {
                statusText = "누적 집중 : " + this.data.getFormattedElapsedFocus();
            }
        }
        this.chapterLabel.setText(statusText);

        boolean locked = this.data.isRunning() || this.data.getElapsedFocusSeconds() > 0;
        this.modeCombo.setEnabled(!locked);
        this.hourSpinner.setEnabled(!locked);
        this.minuteSpinner.setEnabled(!locked);
        this.pomoFocusSpinner.setEnabled(!locked);
        this.pomoRestSpinner.setEnabled(!locked);
        this.pomoSetSpinner.setEnabled(!locked);
        for (int i = 0; i < this.presetButtons.size(); i = i + 1) {
            this.presetButtons.get(i).setEnabled(!locked);
        }

        if (this.data.isFinished()) {
            this.startButton.setText("다시 시작");
        } else if (this.data.isRunning()) {
            this.startButton.setText("일시정지");
        } else if (this.data.getElapsedFocusSeconds() > 0) {
            this.startButton.setText("계속");
        } else {
            this.startButton.setText("시작");
        }

        this.stageCanvas.repaint();
    }

    public StageCanvas getStageCanvas() {
        return this.stageCanvas;
    }

    public TimerData getTimerData() {
        return this.data;
    }

    public SceneTransition getSceneTransition() {
        return this.transition;
    }

    /**
     * 배경 -> 캐릭터 -> 전경(책상/책/스탠드/휴식 오버레이) -> 말풍선 순으로 그리는 캔버스
     */
    public class StageCanvas extends JPanel {

        public StageCanvas() {
            setOpaque(true);
            setBackground(PixelTheme.PARCHMENT);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g;
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION,
                    RenderingHints.VALUE_INTERPOLATION_NEAREST_NEIGHBOR);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING,
                    RenderingHints.VALUE_TEXT_ANTIALIAS_OFF);

            int w = getWidth();
            int h = getHeight();
            int sceneUnit = 2;
            int charUnit = 3;
            if (w < 320 || h < 200) {
                sceneUnit = 1;
                charUnit = 2;
            }

            double dayPhase = data.getWorldDayPhase();
            if (transition.isActive()) {
                transition.draw(g2, w, h, dayPhase, animTick, sceneUnit, charUnit);
                return;
            }

            int lifeStage = data.getLifeStageIndex();
            int goldCount = data.getGoldBarCount();
            boolean resting = data.isVisualResting();

            PixelScene.drawBackground(g2, 0, 0, w, h,
                    lifeStage, goldCount, resting, dayPhase, animTick, sceneUnit);

            PetStage activeStage;
            if (lifeStage == 0) {
                activeStage = eggStage;
            } else if (lifeStage <= 2) {
                activeStage = chickStage;
            } else {
                activeStage = roosterStage;
            }
            activeStage.drawCharacter(g2, w, h, data, animTick);
            String restBadge = "휴식 중";
            if (data.getMode() == TimerData.MODE_POMODORO && data.isResting()) {
                restBadge = "휴식 중 · " + data.getPomodoroSet()
                        + "/" + data.getPomodoroTotalSets() + "세트";
            }
            PixelScene.drawForeground(g2, 0, 0, w, h,
                    lifeStage, data.getStudyBookCount(), resting, dayPhase, animTick, sceneUnit, true, restBadge);
            activeStage.drawBubble(g2, w, h, data, animTick);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                MainApp app = new MainApp();
                app.setVisible(true);
            }
        });
    }
}
