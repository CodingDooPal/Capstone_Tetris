import java.io.*;
import java.net.ServerSocket;
import java.net.Socket;

/* 
* 데이터 송수신에 사용하는 커맨드
*
* LOGIN: 로그인
* SIGN_UP: 회원가입
* UPDATE_SCORE: 최고점수 갱신
* GET_USER_INFO: 유저 정보 얻기
* GET_RANGKING_TABLE: 순위 정보 얻기 
* 
*/ 
enum TCPCommand {
	LOGIN, SIGN_UP, UPDATE_SCORE, GET_USER_INFO, GET_RANKING_TABLE,
    SUCCESS // SUCCESS: 패킷 송수신 성공 메시지
}

/* 
* cmd 실행 시 
* 컴파일: javac -cp ".;lib/mysql-connector-j-26.7.0.jar" *.java
* 실행: java -cp ".;lib/mysql-connector-j-26.7.0.jar" TetrisServer
*
*/

public class TetrisServer extends Thread {
    private InputStream is;
    private OutputStream os;
    private ServerSocket serverSocket;
    private ObjectInputStream ois;
    private ObjectOutputStream oos;
    private final UserManagement um = new UserManagement();
    Socket socket;
    
    // 서버 실행 부분
    public void run() {
        // DB 설정
        DBInitializer initializer = new DBInitializer();
        try {
            initializer.init();
        } catch(Exception e) {
            e.printStackTrace();
        }

        // 서버 소켓 생성 및 리스닝 대기
        try {
            serverSocket = new ServerSocket(8090);
            while(true) {
                System.out.println("수신가능");
                socket = serverSocket.accept();
                System.out.println("Client: " + socket.getInetAddress());
                is = socket.getInputStream();
                os = socket.getOutputStream();
                ois = new ObjectInputStream(is);
                oos = new ObjectOutputStream(os);

                // 수신할 데이터가 있으면 받는다.
                String[] receiveData = (String[])ois.readObject();
                dispatch(receiveData);
            }
        } catch(Exception e) {
            e.printStackTrace();
        }
    }

    // 배열 첫 번째 원소 -> TCPCommand
    // TCPCommand에 맞는 작업을 진행
    private void dispatch(String[] receiveData) {
    TCPCommand cmd;
    // 알 수 없는 명령어(TCPCommand)는 예외 처리
    try {
        cmd = TCPCommand.valueOf(receiveData[0]);
    } catch (Exception e) {
        System.out.println("알 수 없는 명령: " + receiveData[0]);
        return;
    }

    switch (cmd) {
        case LOGIN:
            sendMessage(um.userLogin(receiveData));
            break;
        case SIGN_UP:
            sendMessage(um.userSignup(receiveData));
            break;
        case UPDATE_SCORE:
            sendMessage(um.updateScore(receiveData));
            break;
        case GET_USER_INFO:
            sendMessage(um.getUserInfo(receiveData));
            break;
        case GET_RANKING_TABLE:
            sendMessage(um.getRankingTable());
            break;
        default:
            // 위의 익셉션으로 걸러지지 못 했을 경우 다시 한 번 오류 메시지 출력
            System.out.println("알 수 없는 명령: " + receiveData[0]);
            break;
        }
    }

    // 데이터 전송함수
    private void sendMessage(String[] sendData) {
        try {
            oos.writeObject(sendData);
            oos.flush();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    public static void main(String[] args) {
        new TetrisServer().start();
    }
}