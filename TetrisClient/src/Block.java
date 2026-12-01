import java.awt.Image;
import java.util.EnumMap;
import java.util.Map;
import javax.swing.ImageIcon;

// 회전축(0, 0)을 기준으로 상대좌표를 구해 블럭의 모양을 그린다.
// X축: (-): 왼쪽, (+): 오른쪽
// Y축: (-): 위쪽, (+): 아래쪽

enum BlockType {		
	// 하늘색(1)
	// OXOO
	I(new int[][] {
		{0, 0}, {-1, 0}, {1, 0}, {2, 0}
	}),
	
	// 노란색(2)
	// XO
	// OO
	O(new int[][] {
		{0, 0}, {0, 1}, {1, 0}, {1, 1}
	}),
	
	// 빨강색(3)
	// OO
	//  XO
	Z(new int[][] {
		{0, 0}, {-1, -1}, {1, 0}, {0, -1}
	}),
	
	// 초록색(4)
	//  OO
	// OX
	S(new int[][] {
		{0, 0}, {-1, 0}, {1, -1}, {0, -1} 
	}),
	
	// 파란색(5)
	// O
	// OXO
	J(new int[][] {
		{0, 0}, {-1, -1}, {1, 0}, {-1, 0}
	}),
	
	// 주황색(6)
	//   O
	// OXO
	L(new int[][] {
		{0, 0}, {-1, 0}, {1, 0}, {1, -1}
	}),
	
	// 보라색(7)
	//  O
	// OXO
	T(new int[][] {
		{0, 0}, {-1, 0}, {1, 0}, {0, -1}
	}),
	
	// 분홍색(8)
	//  O
	// OXO
	//  O
	X(new int[][] {
		{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {0, 1}
	}),
	
	// 갈색(9)
	//  O
	//  X
	// OOO
	A_T(new int[][] {
		{0, 0}, {-1, 1}, {1, 1}, {0, 1}, {0, -1}		
	});
	
	private final int[][] shape;
	
	private BlockType(int[][] shape) {
		this.shape = shape;
	}
	
	// 모양 반환
	public int[][] getShape() {
		return this.shape;
	}
}

public class Block {
	private BlockType type;
	private final int CELL = 30; // 한 블럭: 30px
	
	private int[][] shape; // 블럭의 현재 모양
	
	// 블럭의 XY 좌표
	private int blockX = 120;
	private int blockY = 30;
	
	// 블럭 회전 보정(WallKick)할 때 사용 
	// 제자리, 왼쪽 1칸, 오른쪽 1칸, 위쪽 1칸, 왼쪽 2칸, 오른쪽 2칸
	private final int[][] KICKS = {
		{0, 0}, {-1, 0}, {1, 0}, {0, -1}, {-2, 0}, {2, 0}
	};
	
	public Block(final BlockType type) {
		setBlockType(type);
	}

	// BlockType 설정 및 반환
	public void setBlockType(BlockType type) {
		this.type = type;
		this.shape = type.getShape();
	}
	
	public BlockType getBlockType() {
		return type;
	}
	
	// BlockType에 따라 사용해야 할 Image 객체(BlockImage, BlockLine) 반환
	public Image getBlockImage() {
		return BlockImage.getBlockImage(this);
	}
	
	public Image getBlockLine() {
		return BlockImage.getBlockLine(this);
	}
	
	// BlockShape 설정 및 반환
	private void setBlockShape(final int[][] shape) {
		this.shape = shape;
	}
	
	public int[][] getBlockShape() {
		return shape;
	}
	
	// 블럭의 XY 좌표 설정 및 반환
	public void setBlockX(final int blockX) {
		this.blockX = blockX;
	}
	
	public void setBlockY(final int blockY) {
		this.blockY = blockY;
	}
	
	public int getBlockX() {
		return blockX;
	}
	
	public int getBlockY() {
		return blockY;
	}
	
	// 왼쪽으로 이동
	public void moveLeft() {
		if(canMove(GameBoard.getBoard(), shape, -1, 0)) {
			setBlockX(blockX - CELL);
		}
	}
	
	// 오른쪽으로 이동
	public void moveRight() {
		if(canMove(GameBoard.getBoard(), shape, 1, 0)) {
			setBlockX(blockX + CELL);
		}
	}

	// 한 칸 아래로 이동
	public void softDrop() {
		if(canMove(GameBoard.getBoard(), shape, 0, 1)) {
			setBlockY(blockY + CELL);
		}
	}
	
	// 맨 아래로 이동
	public void hardDrop() {
		// while 문으로 canMove 할 수 있는 데까지 아래로 계속 내린다.
		while(canMove(GameBoard.getBoard(), shape, 0, 1)) {
			setBlockY(blockY + CELL);
		}
	}
	
	// BlockType.O, BlockType.X는 회전 시에도 모양이 동일하기 떄문에 회전 자체를 하지 못 하도록 설정
	
	// 시계 방향으로 90도 회전
	// shape[x][y] => shape[-y][x]
	public void clockwiseRotate() {
		if (type == BlockType.O || type == BlockType.X) {
			return;
		}
		
		int[][] result = new int[shape.length][2];
		for(int i = 0; i < shape.length; ++i) {
			result[i][0] = -shape[i][1];
			result[i][1] = shape[i][0];
		}
		
		// 회전 보정
		wallKick(result);
	}
	
	// 반시계 방향으로 90도 회전
	// shape[x][y] => shape[y][-x]
	public void counterclockwiseRotate() {
		if (type == BlockType.O || type == BlockType.X) {
			return;
		}
		
		int[][] result = new int[shape.length][2];
		for(int i = 0; i < shape.length; ++i) {
			result[i][0] = shape[i][1];
			result[i][1] = -shape[i][0];
		}
		
		// 회전 보정
		wallKick(result);
	}
	
	/*
	 * canMove(충돌 감지 함수)
	 * 
	 * 블럭이 이동 또는 회전 시 충돌되는 부분이 있는지 검사한다.
	 * 각 블럭을 구성하는 모든 칸을 대상으로 검사한다.  
	 * 문제가 없다면 true, 충돌이 발생하면 false를 반환한다.
	 * 
	 */
	
	public boolean canMove(final int[][] gameBoard, final int[][] shape, final int dx, final int dy) {
		for(int[] cell : shape) {
			int x = blockX / 30 + cell[0] + dx;
			int y = blockY / 30 + cell[1] + dy;
			
			// 블럭이 좌우 밖으로 나가는지 확인
			if(x < 0 || x > 9) {
				return false;
			}
			
			// 블럭이 바닥에 닿았는지 확인
			if(y > 21) {
				return false;
			}
			
			// 블럭이 다른 블럭과 겹치는지 확인
			if(y >= 2  && gameBoard[y][x] != 0) {
				return false;
			}
		}
		
		return true;
	}
	
	// 내려갈 공간이 없는 블럭을 유효한 위치(gameBoard의 값이 0인 공간)에 고정한다.
	// 만약 고정 위치가 유효하지 않다면 0을 반환,
	// 고정 위치가 유효하면 해당 블럭의 칸 수를 반환한다.
	public int lock(final int[][] gameBoard) {
		// 모든 칸을 검사
		for(int[] cell : shape) {
			int x = blockX / 30 + cell[0];
			int y = blockY / 30 + cell[1];
			
			// 블럭이 고정 불가능한 위치에 있으면 게임 오버로 처리한다.
			if(x < 0 || x > 9 || y < 2 || y > 21) {
				return 0;
			}
		}
		
		// 블럭의 위치에 대응하는 gameBoard 위치에 값을 저장
		for(int[] cell : shape) {
			int x = blockX / 30 + cell[0];
			int y = blockY / 30 + cell[1];
			
			// BlockType.shape(블럭 모양)에 따른 enum.ordinal(int 타입 정수) + 1로 저장한다.
			// 나중에 색상을 원활하게 고르기 위함.
			gameBoard[y][x] = type.ordinal() + 1;
		}
		
		// 블럭의 size(블럭을 구성하는 칸 수) 반환
		return this.shape.length;
	}
	
	// 회전 시 블럭의 위치를 보정해주는 함수
	// Kicks 배열에 저장된 상대 좌표를 따라 회전된 블럭이 유효한 위치에 놓여질 때까지 반복
	private void wallKick(final int[][] rotated) {
	    for (int[] k : KICKS) {
	    	// 블럭의 위치가 유효하면 해당 위치에 블럭을 둔다.
	        if (canMove(GameBoard.getBoard(), rotated, k[0], k[1])) {
	            setBlockShape(rotated);
	            setBlockX(blockX + k[0] * CELL);
	            setBlockY(blockY + k[1] * CELL);
	            return;
	        }
	    }
	}
	
}

// BlockType에 따른 블럭의 "이미지"와 블럭의 "라인 이미지"를 MAP으로 연결
// BlockType을 토대로 사용해야 할 색깔의 블럭 이미지를 추출하도록 설계
class BlockImage {
	// 블럭 이미지와 라인 이미지를 미리 불러온다.
	private final Image yellowBlock =
    		new ImageIcon(getClass().getResource("/images/YellowBlock.png")).getImage();
	private final Image cyanBlock =
	        new ImageIcon(getClass().getResource("/images/CyanBlock.png")).getImage();
	private final Image redBlock =
	        new ImageIcon(getClass().getResource("/images/RedBlock.png")).getImage();
	private final Image greenBlock =
	        new ImageIcon(getClass().getResource("/images/GreenBlock.png")).getImage();
	private final Image blueBlock =
	        new ImageIcon(getClass().getResource("/images/BlueBlock.png")).getImage();
	private final Image orangeBlock =
	        new ImageIcon(getClass().getResource("/images/OrangeBlock.png")).getImage();
	private final Image pinkBlock =
	        new ImageIcon(getClass().getResource("/images/PinkBlock.png")).getImage();
	private final Image purpleBlock =
	        new ImageIcon(getClass().getResource("/images/PurpleBlock.png")).getImage();
	private final Image brownBlock =
	        new ImageIcon(getClass().getResource("/images/BrownBlock.png")).getImage();
	
	private final Image yellowLine =
    		new ImageIcon(getClass().getResource("/images/YellowLine.png")).getImage();
	private final Image cyanLine =
	        new ImageIcon(getClass().getResource("/images/CyanLine.png")).getImage();
	private final Image redLine =
	        new ImageIcon(getClass().getResource("/images/RedLine.png")).getImage();
	private final Image greenLine =
	        new ImageIcon(getClass().getResource("/images/GreenLine.png")).getImage();
	private final Image blueLine =
	        new ImageIcon(getClass().getResource("/images/BlueLine.png")).getImage();
	private final Image orangeLine =
	        new ImageIcon(getClass().getResource("/images/OrangeLine.png")).getImage();
	private final Image pinkLine =
	        new ImageIcon(getClass().getResource("/images/PinkLine.png")).getImage();
	private final Image purpleLine =
	        new ImageIcon(getClass().getResource("/images/PurpleLine.png")).getImage();
	private final Image brownLine =
	        new ImageIcon(getClass().getResource("/images/BrownLine.png")).getImage();
	
	// GameBoard의 외곽 라인과 게임 오버 라인에 대한 이미지
    private final Image outLine = new ImageIcon(getClass().getResource("/images/OutLine.png")).getImage();
    private final Image gameOverLine = new ImageIcon(getClass().getResource("/images/GameOverLine.png")).getImage();
	
	// <BlockType, 블럭 이미지>, <BlockType, 블럭 라인 이미지>를 연결한 두 개의 Map 생성
	private static Map<BlockType, Image> TypeImageMap = new EnumMap<BlockType, Image>(BlockType.class);
	private static Map<BlockType, Image> TypeLineMap = new EnumMap<BlockType, Image>(BlockType.class);
	
	public BlockImage() {
		initTypeImageMap();
		initTypeLineMap();
	}
	
	// TypeImageMap 반환 함수
	public static Map<BlockType, Image> getTypeImageMap() {
		return TypeImageMap;
	}
	
	// BlockType에 맞는 BlockImage(or BlockLine).png를 반환하는 함수
	public static Image getBlockImage(final Block block) {
		return TypeImageMap.get(block.getBlockType());
	}
	
	public static Image getBlockLine(final Block block) {
		return TypeLineMap.get(block.getBlockType());
	}
	
	// 블럭 이미지 반환 함수
	public Image getCyanBlockImage() {
		return cyanBlock;
	}
	
	public Image getYellowBlockImage() {
		return yellowBlock;
	}
	
	public Image getRedBlockImage() {
		return redBlock;
	}
	
	public Image getGreenBlockImage() {
		return greenBlock;
	}
	
	public Image getBlueBlockImage() {
		return blueBlock;
	}
	
	public Image getOrangeBlockImage() {
		return orangeBlock;
	}
	
	public Image getPurpleBlockImage() {
		return purpleBlock;
	}
	
	public Image getPinkBlockImage() {
		return pinkBlock;
	}
	
	public Image getBrownBlockImage() {
		return brownBlock;
	}
	
	// 외곽 라인과 게임 오버 라인 이미지 반환
	public Image getOutLine() {
		return outLine;
	}
	
	public Image getGameOverLine() {
		return gameOverLine;
	}
	
	// 두 Map에 BlockType에 따른 알맞은 이미지 연결
	private void initTypeImageMap() {
    	TypeImageMap.put(BlockType.I, cyanBlock);
    	TypeImageMap.put(BlockType.O, yellowBlock);
    	TypeImageMap.put(BlockType.Z, redBlock);
    	TypeImageMap.put(BlockType.S, greenBlock);
    	TypeImageMap.put(BlockType.J, blueBlock);
    	TypeImageMap.put(BlockType.L, orangeBlock);
    	TypeImageMap.put(BlockType.T, purpleBlock);
    	TypeImageMap.put(BlockType.X, pinkBlock);
    	TypeImageMap.put(BlockType.A_T, brownBlock);
    }
	
	private void initTypeLineMap() {
		TypeLineMap.put(BlockType.I, cyanLine);
    	TypeLineMap.put(BlockType.O, yellowLine);
    	TypeLineMap.put(BlockType.Z, redLine);
    	TypeLineMap.put(BlockType.S, greenLine);
    	TypeLineMap.put(BlockType.J, blueLine);
    	TypeLineMap.put(BlockType.L, orangeLine);
    	TypeLineMap.put(BlockType.T, purpleLine);
    	TypeLineMap.put(BlockType.X, pinkLine);
    	TypeLineMap.put(BlockType.A_T, brownLine);
	}
}


