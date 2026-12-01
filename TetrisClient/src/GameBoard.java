// 게임 보드 정의
public class GameBoard {
	private static int[][] gameBoard = new int[22][10];
	
	/*
	 * x: 0~9, y:0~19 사용해서 총 가로(10)x세로(20 + 추가공간 2(내려오는 블럭을 확인하기 위한 여분의 공간))
	 *
	 * 값에 따른 블럭 유무
	 * 0: 빈 공간
	 * 1~9: 블럭이 있는 공간(BlockType에 따라 저장) => BlockType에 따른 블럭의 색을 구현하기 위함 
	 * 
	 */
	
	public GameBoard() {
		
	}
	
	public static void setBoard(final int[][] board) {
		gameBoard = board;
	}
	
	public static int[][] getBoard() {
		return gameBoard;
	}
	
	// 게임 보드 초기화
	public static void initBoard() {
		for(int x = 0; x < 10; ++x) {
			for(int y = 0; y < 22; ++y) {
				gameBoard[y][x] = 0;
			}
		}
		
		
	}
	
	// 완성된 라인이 있는지 체크
	// 있다면 해당 라인을 삭제 후 위의 라인을 한 칸 아래로 당긴다.
	public static void lineCheck(GamePanel gamePanel) {
		for(int y = 2; y < 22; ++y) {
			for(int x = 0; x < 10; ++x) {
				if(gameBoard[y][x] == 0) {
					break;
				}
				
				// 라인이 완성된 경우
				if(x == 9 && gameBoard[y][x] != 0) {
					// 완성된 줄에서부터 위로 한 칸씩 올라가며 블럭을 아래로 당긴다.
					for(int m = y; m > 2; --m) {
						for(int n = 0; n < 10; ++n) {
							gameBoard[m][n] = gameBoard[m - 1][n];
						}
					}
					
					// 맨 윗줄 비우기
					for(int n = 0; n < 10; ++n) {
						gameBoard[2][n] = 0;
					}

					
					// 점수 250 증가
					int currentScore = gamePanel.getScore();
					gamePanel.setScore(currentScore + 250);
					
					// 현재 점수를 콘솔에 띄우는 테스트 코드
					// System.out.println("Score: " + gamePanel.getScore());
					
					--y; // 라인을 당긴 후 해당 줄 다시 검사
				}
			}
		}
	}
}
