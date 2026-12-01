import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
// 랜덤
import java.util.Random;

// 각 화면을 나타내기 위한 enum
enum Screen { 
	LOGIN, SIGNUP, MENU, GAME, SCORE, USERINFO
}

public class MainFrame extends JFrame {
	private final CardLayout cards = new CardLayout();
	private final JPanel mainPanel = new JPanel(cards);
	private final Screen screenInit = Screen.LOGIN;
	
	private final LoginPanel loginPanel = new LoginPanel(this);
	private final SignupPanel signupPanel = new SignupPanel(this);
	private final MenuPanel menuPanel = new MenuPanel(this);
	private final GamePanel gamePanel = new GamePanel(this);
	private final ScorePanel scorePanel = new ScorePanel(this);
	private final UserInfoPanel userInfoPanel = new UserInfoPanel(this);
	
	private int userNumber = -1; // 로그아웃 상태
	
	public MainFrame(String title) {
		super(title);
		
		// mainPanel에 각 Panel 추가하고, JFrame에 mainPanel 추가
		addPanels();
		add(mainPanel);
		
		setResizable(false); // 사용자가 창 크기 변경을 못 하게 변경
		setSize(800, 850); // 기본 창 크기 800x850
		setVisible(true); 
		
		// 시작 화면 = 로그인 화면
		cards.show(mainPanel, screenInit.name());
	}
	
	// 화면 전환 시 필요한 작업들 수행
	public void changeScreen(Screen screenState) {
		switch(screenState) {
		case LOGIN:
			// 로그인 창의 TextPanel 값 초기화
			loginPanel.initLabel();
			break;
		case SIGNUP:
			// 회원가입 창의 TextPanel 값 초기화
			signupPanel.initLabel();
			break;
		case MENU:
		    break;
		case SCORE:
			// 랭킹 테이블 불러오기
			String[] rankingTable = getRankingTable();
			scorePanel.setRankingTable(rankingTable);
			
			if(rankingTable[1].equals(TCPCommand.SUCCESS.name())) {
				scorePanel.displayRankingTable();
			}
			// 불러오기에 실패하면 콘솔에 에러 메시지 출력
			else {
				System.out.println("순위표를 불러오는 것에 실패했습니다.");
			}
			break;
		case USERINFO:
			// 유저 정보 불러오기
			String[] userInfo = getUserInfo();
			userInfoPanel.setUserInfo(userInfo);
						
			if(userInfo[1].equals(TCPCommand.SUCCESS.name())) {
				userInfoPanel.displayUserInfo();
			}
			// 불러오기에 실패하면 콘솔에 에러 메시지 출력
			else {
				System.out.println("유저 정보를 불러오는 것에 실패했습니다.");
			}
			break;
		case GAME:
			gamePanel.getGameTimer().start();
			break;
		default:
			System.out.println("유효하지 않은 Screen 값입니다.");
			break;
		}
		
	    cards.show(mainPanel, screenState.name());
	}
	
	// 생성한 패널을 mainPanel의 card로 추가
	private void addPanels() {
		mainPanel.add(loginPanel, Screen.LOGIN.name());
		mainPanel.add(signupPanel, Screen.SIGNUP.name());
		mainPanel.add(menuPanel, Screen.MENU.name());
		mainPanel.add(gamePanel, Screen.GAME.name());
		mainPanel.add(scorePanel, Screen.SCORE.name());
		mainPanel.add(userInfoPanel, Screen.USERINFO.name());
	}
	
	public void setUserNumber(int userNumber) {
		this.userNumber = userNumber;
	}
	
	public int getUserNumber() {
		return userNumber;
	}
	
	// 로그아웃 시 userNumber = -1로 변경
	public void logout() {
		userNumber = -1;
	}
	
	private String[] getRankingTable() {
		String[] sendData = RequestData.createRankingTableRequest();
		
		TCPTx tcp = new TCPTx();
		String[] receiveData = tcp.request(sendData);
		tcp.socketClose();
		
		return receiveData;
	}
	
	private String[] getUserInfo() {
		String[] sendData = RequestData.createUserInfoRequest(String.valueOf(this.getUserNumber()));
		
		TCPTx tcp = new TCPTx();
		String[] receiveData = tcp.request(sendData);
		tcp.socketClose();
		
		return receiveData;		
	}
}

class LoginPanel extends JPanel implements ActionListener{
	private final MainFrame mainFrame;
	
	private final JButton loginButton;
    private final JButton signupButton;
    private final JButton exitButton;
	
	private final JTextField idTextField;
	private final JPasswordField  passwordTextField;
	
	// 에러 메시지 라벨들의 위치를 미리 지정하기 위해 생성한 배열
	private JLabel[] errorMessageLabels = new JLabel[4];
	
	private final int TEXT_FIELD_X = 250;
	private final int TEXT_FIELD_WIDTH = 300;
	private final int TEXT_FIELD_HEIGHT = 40;
	
	private final int BUTTON_WIDTH = 140;
	private final int BUTTON_HEIGHT = 40;
	
	private final int LABEL_X = 180;
	private final int LABEL_WIDTH = 70;
	private final int LABEL_HEIGHT = 40;
	
	public LoginPanel(MainFrame mainFrame) {
		setLayout(null);
		this.mainFrame = mainFrame;
		
		idTextField = new JTextField(20);
		passwordTextField = new JPasswordField(20);

        loginButton = new JButton("로그인");
        signupButton = new JButton("회원가입");
        exitButton = new JButton("게임 종료");

        loginButton.addActionListener(this);
        signupButton.addActionListener(this);
        exitButton.addActionListener(this);
        
        // 각 요소들의 위치 지정 및 추가
        idTextField.setBounds(TEXT_FIELD_X, 200, TEXT_FIELD_WIDTH, TEXT_FIELD_HEIGHT);
        passwordTextField.setBounds(TEXT_FIELD_X, 250, TEXT_FIELD_WIDTH, TEXT_FIELD_HEIGHT);

        loginButton.setBounds(250, 310, BUTTON_WIDTH, BUTTON_HEIGHT);
        signupButton.setBounds(410, 310, BUTTON_WIDTH, BUTTON_HEIGHT);
        exitButton.setBounds(600, 580, 150, 50);

        JLabel idLabel = new JLabel("ID");
        idLabel.setBounds(LABEL_X, 200, LABEL_WIDTH, LABEL_HEIGHT);
        add(idLabel);
        add(idTextField);

        JLabel passwordLabel = new JLabel("Password");
        passwordLabel.setBounds(LABEL_X, 250, LABEL_WIDTH, LABEL_HEIGHT);
        add(passwordLabel);
        add(passwordTextField);
        
        // 에러 메시지 라벨들의 위치 미리 할당
     	for(int i = 0; i < errorMessageLabels.length; ++i) {
     		errorMessageLabels[i] = new JLabel("");
     		errorMessageLabels[i].setBounds(LABEL_X, 400 + i * 30, 350, LABEL_HEIGHT);
     	    add(errorMessageLabels[i]);	
     	}
        
        add(loginButton);
        add(signupButton);
        add(exitButton);
	}
	
	@Override
	public void actionPerformed(ActionEvent ae) {
		// 로그인 버튼을 눌렀을 때
		if(ae.getSource() == loginButton) {
			// 로그인 처리
			String[] sendData = RequestData.createLoginRequest(
					idTextField.getText(), new String(passwordTextField.getPassword()));
			String[] receiveData = null;
			
			TCPTx tcp = new TCPTx();
			receiveData = tcp.request(sendData);
			tcp.socketClose();
			
			// 로그인 성공 시 userNumber 저장 후 메뉴로 이동
			if(receiveData[1].equals(TCPCommand.SUCCESS.name())) {
				mainFrame.setUserNumber(Integer.parseInt(receiveData[2]));
				mainFrame.changeScreen(Screen.MENU);
			}
			// 실패 시 에러 메시지 출력
			else {
				this.displayErrorMessage(receiveData);
				System.out.println(receiveData[1]);
			}
		}
		// 회원가입 버튼을 눌렀을 때
		else if (ae.getSource() == signupButton) {
			// 회원가입 화면 이동
			mainFrame.changeScreen(Screen.SIGNUP);
		}
		// 나가기 버튼을 눌렀을 때
		else if (ae.getSource() == exitButton) {
			// 게임 종료
			System.exit(1);
		}
	}
	
	// TextField에 있던 값 지우기
	public void initLabel() {
		idTextField.setText("");
		passwordTextField.setText("");
	}
	
	// 로그인 과정에서 에러 발생 시 해당 에러 메시지를 띄우는 함수
	private void displayErrorMessage(final String[] receiveData) {
		// 기존 정보를 먼저 지우고
		for(int i = 0; i < errorMessageLabels.length; ++i) {
			errorMessageLabels[i].setText("");
		}
		// 새 정보를 입력
		int idx = 1;
		while(receiveData[idx] != null) {
			errorMessageLabels[idx - 1].setText(receiveData[idx++]);
		}
	}
}

class SignupPanel extends JPanel implements ActionListener {
	private final MainFrame mainFrame;
	
	private final JTextField idTextField;
	private final JPasswordField passwordTextField;
	private final JPasswordField repasswordTextField;
	private final JTextField nicknameTextField;
	
	private final JButton confirmButton; // 회원가입 확인 버튼
	private final JButton backButton; // 돌아가기 버튼
	
	// 에러 메시지 라벨들의 위치를 미리 지정하기 위해 생성한 배열
	private JLabel[] errorMessageLabels = new JLabel[6];
	
	private final int TEXT_FIELD_X = 250;
	private final int TEXT_FIELD_WIDTH = 300;
	private final int TEXT_FIELD_HEIGHT = 40;
	
	private final int BUTTON_WIDTH = 150;
	private final int BUTTON_HEIGHT = 50;
	
	private final int LABEL_X = 80;
	private final int LABEL_WIDTH = 170;
	private final int LABEL_HEIGHT = 40;
	
	SignupPanel(MainFrame mainFrame) {
		setLayout(null);
		this.mainFrame = mainFrame;
		
		idTextField = new JTextField(20);
		passwordTextField = new JPasswordField(20);
		repasswordTextField = new JPasswordField(20);
		nicknameTextField = new JTextField(20);
		
		confirmButton = new JButton("회원가입 하기");
		backButton = new JButton("돌아가기");
		
		confirmButton.addActionListener(this);
		backButton.addActionListener(this);
		
        // 각 요소들의 위치 지정 및 추가
		idTextField.setBounds(TEXT_FIELD_X, 150, TEXT_FIELD_WIDTH, TEXT_FIELD_HEIGHT);
		passwordTextField.setBounds(TEXT_FIELD_X, 200, TEXT_FIELD_WIDTH, TEXT_FIELD_HEIGHT);
		repasswordTextField.setBounds(TEXT_FIELD_X, 250, TEXT_FIELD_WIDTH, TEXT_FIELD_HEIGHT);
		nicknameTextField.setBounds(TEXT_FIELD_X, 300, TEXT_FIELD_WIDTH, TEXT_FIELD_HEIGHT);
		
		confirmButton.setBounds(320, 350, BUTTON_WIDTH, BUTTON_HEIGHT);
		backButton.setBounds(600, 580, BUTTON_WIDTH, BUTTON_HEIGHT);
		
		JLabel idLabel = new JLabel("사용할 ID(6~12자)");
        idLabel.setBounds(LABEL_X, 150, LABEL_WIDTH, LABEL_HEIGHT);
        add(idLabel);		
		add(idTextField);
		
		JLabel pwLabel = new JLabel("사용할 Password(8~16자)");
		pwLabel.setBounds(LABEL_X, 200, LABEL_WIDTH, LABEL_HEIGHT);
        add(pwLabel);		
		add(passwordTextField);
		
		JLabel repwLabel = new JLabel("Password 재입력");
		repwLabel.setBounds(LABEL_X, 250, LABEL_WIDTH, LABEL_HEIGHT);
        add(repwLabel);		
		add(repasswordTextField);
		
		JLabel nicknameLabel = new JLabel("사용할 닉네임(2~8자)");
		nicknameLabel.setBounds(LABEL_X, 300, LABEL_WIDTH, LABEL_HEIGHT);
        add(nicknameLabel);		
		add(nicknameTextField);
		
		// 에러 메시지 라벨들의 위치 미리 할당
		for(int i = 0; i < errorMessageLabels.length; ++i) {
			errorMessageLabels[i] = new JLabel("");
			errorMessageLabels[i].setBounds(LABEL_X, 400 + i * 30, 350, LABEL_HEIGHT);
	        add(errorMessageLabels[i]);	
		}
        
		add(confirmButton);
		add(backButton);
	}	
	
	@Override
	public void actionPerformed(ActionEvent ae) {
		// TODO Auto-generated method stub
		
		// 회원가입 확인 버튼을 눌렀을 때
		if(ae.getSource() == confirmButton) {
			// 회원가입 처리
			String[] sendData = RequestData.createSignupRequest(
					idTextField.getText(), new String(passwordTextField.getPassword()), 
					new String(repasswordTextField.getPassword()), nicknameTextField.getText());
			String[] receiveData = null;
			
			TCPTx tcp = new TCPTx();
			receiveData = tcp.request(sendData);
			tcp.socketClose();
			
			// 성공 시 로그인 화면으로 이동
			if(receiveData[1].equals(TCPCommand.SUCCESS.name())) {
				mainFrame.changeScreen(Screen.LOGIN);
			}
			// 실패 시 에러 메시지 출력
			else {
				this.displayErrorMessage(receiveData);
			}
		}
		// 돌아가기 버튼을 눌렀을 때
		else if (ae.getSource() == backButton) {
			// 로그인 화면으로 돌아가기
			mainFrame.changeScreen(Screen.LOGIN);
		}
	}
	
	// TextField에 있던 값 지우기
	public void initLabel() {
		idTextField.setText("");
		passwordTextField.setText("");
		repasswordTextField.setText("");
		nicknameTextField.setText("");
	}
	
	// 회원가입 과정에서 에러 발생 시 해당 에러 메시지를 띄우는 함수 
	private void displayErrorMessage(final String[] receiveData) {
		// 기존 정보를 먼저 지우고
		for(int i = 0; i < errorMessageLabels.length; ++i) {
			errorMessageLabels[i].setText("");
		}
		// 새 정보를 입력
		int idx = 2;
		while(receiveData[idx] != null) {
			errorMessageLabels[idx - 2].setText(receiveData[idx++]);
		}
	}
}

class MenuPanel extends JPanel implements ActionListener {
	private final MainFrame mainFrame;
	
	private final JButton gameButton;
	private final JButton scoreButton;
	private final JButton userinfoButton;
	private final JButton logoutButton;
	
	private final int BUTTON_X = 300;
	private final int BUTTON_WIDTH = 200;
	private final int BUTTON_HEIGHT = 50;

	public MenuPanel(MainFrame mainFrame) {
		setLayout(null);
		this.mainFrame = mainFrame;
		
		gameButton = new JButton("게임 시작");
		scoreButton = new JButton("순위표");
		userinfoButton = new JButton("사용자 정보");
		logoutButton = new JButton("로그아웃");
		
		// 각 요소들의 위치 지정 및 추가		
		gameButton.setBounds(BUTTON_X, 150, BUTTON_WIDTH, BUTTON_HEIGHT);
		scoreButton.setBounds(BUTTON_X, 250, BUTTON_WIDTH, BUTTON_HEIGHT);
		userinfoButton.setBounds(BUTTON_X, 350, BUTTON_WIDTH, BUTTON_HEIGHT);
		logoutButton.setBounds(600, 580, 150, 50);
		
		gameButton.addActionListener(this);
		scoreButton.addActionListener(this);
		userinfoButton.addActionListener(this);
		logoutButton.addActionListener(this);
		
		add(gameButton);
		add(scoreButton);
		add(userinfoButton);
		add(logoutButton);
	}
	
	
	@Override
	public void actionPerformed(ActionEvent ae) {
		// TODO Auto-generated method stub
		
		// 게임시작 버튼을 눌렀을 때
		if(ae.getSource() == gameButton) {
			// 게임 화면으로 이동
			mainFrame.changeScreen(Screen.GAME);
		}
		// 순위표 버튼을 눌렀을 때
		else if (ae.getSource() == scoreButton) {
			// 순위표 화면으로 이동
			mainFrame.changeScreen(Screen.SCORE);
		}
		// 사용자 정보 버튼을 눌렀을 때
		else if (ae.getSource() == userinfoButton) {
			// 사용자 정보 화면으로 이동
			mainFrame.changeScreen(Screen.USERINFO);
		}
		// 로그아웃 버튼을 눌렀을 때
		else if (ae.getSource() == logoutButton) {
			// 로그인 화면으로 이동
			mainFrame.logout();
			mainFrame.changeScreen(Screen.LOGIN);
		}
		
	}	
}

class GamePanel extends JPanel implements ActionListener {
	private final MainFrame mainFrame;
	private final GameDisplay gameDisplay;
	
	private final JButton backButton;	
	private final JLabel nextBlockLabel;
	private JLabel scoreLabel;
	
	// 키 이벤트 리스너
	private final KeyEventListener keyEL;
	
	// 난수 생성기
    private Random random = new Random();
	
	// 반복 타이머
	private Timer gameTimer;
    
    // 게임 점수
    private int score = 0;
	
	public GamePanel(MainFrame mainFrame) {
		this.mainFrame = mainFrame;
		setLayout(null);
		
		gameDisplay = new GameDisplay(this.selectionBlockType(), this.selectionBlockType());
		initBlockState(); // 생성된 블럭을 초기화
		gameDisplay.setLayout(null); // gameDisplay가 배치 관리자를 사용하지 않도록 설정
		
		gameDisplay.setBounds(50, 110, 510, 660);
		gameDisplay.setBackground(Color.BLACK); // 배경색을 검은색으로 설정
		
		backButton = new JButton("뒤로가기");
		nextBlockLabel = new JLabel("Next Block");
		scoreLabel = new JLabel("현재 점수: " + String.valueOf(score));
		
		// 각 요소들의 위치 지정 및 추가
		backButton.setBounds(600, 580, 150, 50);
		nextBlockLabel.setBounds(390, 5, 100, 30);
		scoreLabel.setBounds(360, 240, 100, 30);
		
		nextBlockLabel.setForeground(Color.WHITE); // 글자 색을 하얀색으로 설정
		scoreLabel.setForeground(Color.WHITE);
		
		backButton.addActionListener(this);
		
		// 키 입력
		keyEL = new KeyEventListener(gameDisplay.getFallingBlock(), this);
		gameDisplay.setFocusable(true); // gameDisplay 화면이 나올 때 키 입력을 받는다.
		gameDisplay.addKeyListener(keyEL); // gameDisplay에 keyEL 추가
		
		// 화면 움직이기(500ms마다 갱신)
		gameTimer = new Timer(500, new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
            	// gameDisplay가 화면에 나오면 키 입력을 받도록 설정
            	gameDisplay.requestFocusInWindow();
            	
            	// Y좌표 30 증가(한 칸 아래로)
            	if (gameDisplay.getFallingBlock().canMove(GameBoard.getBoard(), 
            			gameDisplay.getFallingBlock().getBlockShape(), 0, 1)) {
            		// 한 칸 아래로
            		gameDisplay.getFallingBlock().setBlockY(gameDisplay.getFallingBlock().getBlockY() + 30);
            	}
            	// 블럭이 내려갈 수 없게 되면 모양 변경
            	else {            		
            		int size = gameDisplay.getFallingBlock().lock(GameBoard.getBoard());
            		
            		// 블럭을 놓을 공간이 없다면 게임 오버(lock 메서드가 0을 반환하면 유효하지 않은 위치라는 뜻)
            		if(size == 0) {
            			gameTimer.stop();
            			System.out.println("최종 점수: " + score);
            			
            			// 최종 점수를 서버로 보낸다.
            			TCPTx tcp = new TCPTx();
            			String[] sendData = RequestData.createScoreRequest(String.valueOf(score), String.valueOf(mainFrame.getUserNumber()));
            			tcp.request(sendData);
            			tcp.socketClose();
            		
            			// 인게임 내용 초기화
            			resetGame();
                    	
                    	// 2초 대기 후 MENU 화면으로 이동
                    	try {
            				Thread.sleep(2000);
            			} catch(Exception E) {
            				System.out.println("Thread.sleep() 호출 에러");
            			}
                    	mainFrame.changeScreen(Screen.MENU);
                    	return;
            		}
            		
            		// 놓여진 블럭의 칸 수 x 10점 증가
            		score += size * 10;            		
            		
            		// 모양 변경
            		gameDisplay.setFallingBlockType(gameDisplay.getNextBlock().getBlockType());
                    gameDisplay.setNextBlockType(selectionBlockType());
                    // FallingBlock과 NextBlock의 BlockType이 중복되지 않도록 한다.
                    while(gameDisplay.getFallingBlock().getBlockType().name().equals(gameDisplay.getNextBlock().getBlockType().name())) {
                    	gameDisplay.setNextBlockType(selectionBlockType());
                    }
                    gameDisplay.getFallingBlock().setBlockY(30);
                    gameDisplay.getFallingBlock().setBlockX(120);
            	}
            	
            	// 완성된 라인이 있는지 체크
            	GameBoard.lineCheck(GamePanel.this);
                
            	// 블럭 XY좌표 갱신
                gameDisplay.updateBlockXY(gameDisplay.getFallingBlock().getBlockX(), gameDisplay.getFallingBlock().getBlockY());
                
                // 현재 점수 갱신
                scoreLabel.setText("현재 점수: " + String.valueOf(score));
            }
        });
		
		add(gameDisplay);	
		add(backButton);
		gameDisplay.add(nextBlockLabel);
		gameDisplay.add(scoreLabel);
	}
	
	@Override
	public void actionPerformed(ActionEvent ae) {
		// TODO Auto-generated method stub
		
		if(ae.getSource() == backButton) {
			// 게임을 일시 정지 상태로 만든다.
			gameTimer.stop();
			new ConfirmationWindow(mainFrame, this);
		}
	}
	
	// 게임 리셋 함수
	public void resetGame() {
		score = 0;
		scoreLabel.setText("현재 점수: " + String.valueOf(score));
		GameBoard.initBoard();
		initBlockState();
	}
	
	// gameTimer 반환 함수
	public Timer getGameTimer() {
		return gameTimer;
	}
	
	// score 설정 및 반환 함수
	public void setScore(final int score) {
		this.score = score;
	}
	
	public int getScore() {
		return score;
	}
	
	// 게임 오버 or 게임 종료 시 블럭 상태 초기화
	private void initBlockState() {
		gameDisplay.setFallingBlockType(selectionBlockType());
	    gameDisplay.setNextBlockType(selectionBlockType());
	       
	    // FallingBlock과 NextBlock의 BlockType이 중복되지 않도록 한다.
	    // 두 블럭의 BlockType이 같으면 -> 달라질 때까지 nextBlock의 BlockType 변경
	    while(gameDisplay.getFallingBlock().getBlockType().name() == gameDisplay.getNextBlock().getBlockType().name()) {
	    	gameDisplay.setNextBlockType(selectionBlockType());
	    }
		gameDisplay.getFallingBlock().setBlockY(30);
	    gameDisplay.getFallingBlock().setBlockX(120);
	}
	
	// 랜덤으로 블럭 타입 결정
	private BlockType selectionBlockType() {
		int num = random.nextInt(9);
		switch(num) {
		case 0:
			return BlockType.I;
		case 1:
			return BlockType.O;
		case 2:
			return BlockType.Z;
		case 3:
			return BlockType.S;
		case 4:
			return BlockType.J;
		case 5:
			return BlockType.L;
		case 6:
			return BlockType.T;
		case 7:
			return BlockType.X;
		case 8:
			return BlockType.A_T;
		default:
			System.out.println("유효하지 않은 랜덤 값 num입니다.");
			return BlockType.I; // BlockType.I를 대체로 반환
		}
	}
}

// 게임 중간에 나갈 때 출력되는 창
class ConfirmationWindow extends JFrame implements ActionListener {
	private final MainFrame mainFrame;
	private final GamePanel gamePanel;
	
	private final JButton continueButton;
	private final JButton backButton;

	ConfirmationWindow(MainFrame mainFrame, GamePanel gamePanel) {
		this.mainFrame = mainFrame;
		this.gamePanel = gamePanel;
		
		new JFrame("확인 창");
		setLayout(new GridLayout(2, 1));
		JPanel topPanel = new JPanel();
		JPanel bottomPanel = new JPanel();
		
		bottomPanel.setLayout(null);
		
		add(topPanel);
		add(bottomPanel);
		
		// 라벨 생성 후 상단 Panel에 추가
		JLabel label = new JLabel("정말로 나가시겠습니까? 현재 내용은 저장되지 않습니다.");
		topPanel.add(label);
		
		// 버튼 2개 생성 후 하단 Panel에 추가
		continueButton = new JButton("게임 계속하기");
		backButton = new JButton("나가기");
		continueButton.setBounds(50, 0, 150, 50);
		backButton.setBounds(250, 0, 150, 50);
		continueButton.addActionListener(this);
		backButton.addActionListener(this);
		bottomPanel.add(continueButton);
		bottomPanel.add(backButton);
		
		setResizable(false); // 사용자가 창 크기 변경을 못 하게 변경
		setSize(450, 150); // 기본 창 크기 450x150
		setVisible(true);
	}
	
	@Override
	public void actionPerformed(ActionEvent ae) {
		// TODO Auto-generated method stub
		
		// 게임 계속하기 버튼을 눌렀을 때
		if(ae.getSource() == continueButton) {
			this.dispose(); // 해당 창만 종료
			
			// 2초 멈춘 후에 게임 재개
			try {
				Thread.sleep(2000);
			} catch(Exception e) {
				System.out.println("Thread.sleep() 호출 에러");
			}
			gamePanel.getGameTimer().start();					
		}
		// 나가기 버튼을 눌렀을 때
		else {
			this.dispose(); // 해당 창만 종료
			
			// 인게임 내용 초기화
			gamePanel.resetGame();
			
			// 메뉴 화면으로 나가기
			mainFrame.changeScreen(Screen.MENU);
		}
	}
}

class ScorePanel extends JPanel implements ActionListener {
	private final MainFrame mainFrame;
	private final JButton backButton;
	private String[] rankingTable;
	
	private final JLabel[] rankLabels = new JLabel[10];
	
	public ScorePanel(MainFrame mainFrame) {
		setLayout(null);
		this.mainFrame = mainFrame;
		
		// 순위표를 나타낼 라벨들의 위치를 미리 설정
		for (int i = 0; i < 10; ++i) {
		    rankLabels[i] = new JLabel("");
		    rankLabels[i].setBounds(300, 30 + i * 30, 300, 30);
		    add(rankLabels[i]);
		}
		
		backButton = new JButton("돌아가기");
		
		backButton.addActionListener(this);
		backButton.setBounds(600, 580, 150, 50);
	
		add(backButton);				
	}
	
	@Override
	public void actionPerformed(ActionEvent ae) {
		// TODO Auto-generated method stub
		
		// 뒤로가기 버튼을 눌렀을 때
		if(ae.getSource() == backButton) {
			// 메인 화면으로 이동
			mainFrame.changeScreen(Screen.MENU);
		}		
	}
	
	// 현재 순위표를 불러올 때 사용하는 함수
	public void setRankingTable(final String[] rankingTable) {
		this.rankingTable = rankingTable;
	}
	
	// 랭킹 정보를 라벨에 입력하고 보여주는 함수
	public void displayRankingTable() {
		int count = Integer.parseInt(rankingTable[2]);
		
		// 1위~10위까지 순위표에 표시
	    for (int i = 0; i < 10; ++i) {
	        if (i < count) {
	            rankLabels[i].setText((i + 1) + "위  " + rankingTable[3 + i] + "  " + rankingTable[13 + i] + "점");
	        } else {
	            rankLabels[i].setText((i + 1) + "위  -"); // 데이터가 없으면 '-'로 표시
	        }
	    }
	}
}

class UserInfoPanel extends JPanel implements ActionListener {
	private final MainFrame mainFrame;
	
	private final JButton button;
	private final JButton backButton;
	
	private String[] userInfo;
	private final JLabel[] userInfoLabels = new JLabel[3];
	
	public UserInfoPanel(MainFrame mainFrame) {
		setLayout(null);
		this.mainFrame = mainFrame;
		
		// 유저 정보를 나타내는 라벨 위치 미리 조정
		for (int i = 0; i < 3; ++i) {
			userInfoLabels[i] = new JLabel("");
			userInfoLabels[i].setBounds(280, 260 + i * 30, 300, 30);
		    add(userInfoLabels[i]);
		}
		
		button = new JButton("사용자 정보 화면");
		backButton = new JButton("돌아가기");
		
		backButton.addActionListener(this);
		backButton.setBounds(600, 580, 150, 50);
		
		add(button);
		add(backButton);
	}
	
	@Override
	public void actionPerformed(ActionEvent ae) {
		// TODO Auto-generated method stub
		
		// 뒤로가기 버튼을 눌렀을 때
		if(ae.getSource() == backButton) {
			// 메인 화면으로 이동
			mainFrame.changeScreen(Screen.MENU);
		}
		
	}
	
	// 현재 로그인한 사용자의 정보를 불러올 때 사용하는 함수
	public void setUserInfo(final String[] userInfo) {
		this.userInfo = userInfo;
	}
	
	// 사용자 정보를 라벨에 입력
	public void displayUserInfo() {
		userInfoLabels[0].setText("Id: " + userInfo[2]);
		userInfoLabels[1].setText("Nickname: " + userInfo[3]);
		userInfoLabels[2].setText("Best Score: " + userInfo[4]);
	}
}

