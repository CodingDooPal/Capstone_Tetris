import java.awt.*;
import java.awt.event.*;
import java.util.Map;
import java.io.*;

import javax.swing.*;

public class GameDisplay extends JPanel {	    
    private final int CELL = 30; // 블럭 하나의 크기 = 30px
    
    // 블럭 이미지가 저장된 객체
    private final BlockImage BLOCKIMAGE = new BlockImage();
    
    private Block fallingBlock; // 떨어지는 블럭
    private Block nextBlock; // 다음에 나올 블럭
    
    public GameDisplay(final BlockType fallingBlockType, final BlockType nextBlockType) {
    	fallingBlock = new Block(fallingBlockType);
    	nextBlock = new Block(nextBlockType);
    }
    
    // fallingBlock과 nextBlock을 반환하는 함수
    public Block getFallingBlock() {
    	return fallingBlock;
    }
    
    public Block getNextBlock() {
    	return nextBlock;
    }
    
    
    // 블럭 좌표를 갱신하는 함수
    public void updateBlockXY(final int x, final int y) {
        fallingBlock.setBlockX(x);
        fallingBlock.setBlockY(y);
        repaint();
    }
    
    // 떨어지는 블럭의 BlockType을 설정한다.
    public void setFallingBlockType(final BlockType blockType) {
    	fallingBlock.setBlockType(blockType);
    	repaint();
    }
    
    // 다음 블럭의 BlockType을 설정한다.
    public void setNextBlockType(final BlockType blockType) {
    	nextBlock.setBlockType(blockType);
    	repaint();
    }

    // Display에 블럭을 그리는 함수
    @Override
    protected void paintComponent(Graphics g) {
    	super.paintComponent(g);


        // BlockMap 객체에서 image를 불러오는지 확인하기 위한 테스트 코드
        
        /*
        System.out.println("paint: " + this.blockType + " " + 
        fallingBlock.getBlockX() + "," + fallingBlock.getBlockY());
        */
        
        // images 폴더에 저장된 모든 이미지를 정상적으로 불러오는지 확인
        // (블럭 이미지, x, y, x 크기, y 크기, 나타낼 객체);
        /*g.drawImage(map.yellowBlock, 0, 0, CELL, CELL, this);
        g.drawImage(map.cyanBlock, 0, 30, CELL, CELL, this);
        g.drawImage(map.redBlock, 0, 60, CELL, CELL, this);
        g.drawImage(map.greenBlock, 0, 90, CELL, CELL, this);
        g.drawImage(map.blueBlock, 0, 120, CELL, CELL, this);
        g.drawImage(map.orangeBlock, 0, 150, CELL, CELL, this);
        g.drawImage(map.pinkBlock, 0, 180, CELL, CELL, this);
        g.drawImage(map.purpleBlock, 0, 210, CELL, CELL, this);
        g.drawImage(map.brownBlock, 0, 240, CELL, CELL, this);
        */
        
        // GameBoard 가져오기
        int[][] gameBoard = GameBoard.getBoard();
        
		// 세로 경계 그리기
		for(int n = 0; n < 22; ++n) {
			g.drawImage(BLOCKIMAGE.getOutLine(), 300, n * 30, CELL, CELL, this);
		}
		
		// 가로 경계 그리기
		for(int n = 330; n < 510; n += 30) {
			g.drawImage(BLOCKIMAGE.getOutLine(), n, 180, CELL, CELL, this);
		}
		
		// 게임 오버 라인 그리기
		for(int n = 0; n < 10; ++n) {
			g.drawImage(BLOCKIMAGE.getGameOverLine(), n * 30, 30, CELL, CELL, this);
		}
		
        // 게임 보드에 저장된 내용 그리기
        for(int x = 0; x < 10; ++x) {
        	for(int y = 0; y < 22; ++y) {
        		if(gameBoard[y][x] != 0) {
        			g.drawImage(getBlockImage(gameBoard[y][x]), x * 30, y * 30, CELL, CELL, this);
        		}
        	}
        }
        
		// 하드 드롭 위치 그리기
		int num = 0;
		// 내려갈 수 있는 최대치를 계산
		while(fallingBlock.canMove(GameBoard.getBoard(), fallingBlock.getBlockShape(), 0, num + 1)) {
			++num;
		}
		// 최대치로 내려온 곳에 같은 모양의 블럭을 블럭 라인 이미지로 그려 하드 드롭 위치를 그리기
		for (int[] cell : fallingBlock.getBlockShape()) {
			g.drawImage(fallingBlock.getBlockLine(), fallingBlock.getBlockX() + cell[0] * CELL,
	                fallingBlock.getBlockY() + (cell[1] + num) * CELL, CELL, CELL, this);
			
		}
        
		// 떨어지는 블럭 그리기
		for (int[] cell : fallingBlock.getBlockShape()) {
	        g.drawImage(fallingBlock.getBlockImage(), fallingBlock.getBlockX() + cell[0] * CELL,
	                fallingBlock.getBlockY() + cell[1] * CELL, CELL, CELL, this);
	    }
		
		// 다음 블럭 그리기
		for(int[] cell : nextBlock.getBlockShape()) {
			g.drawImage(nextBlock.getBlockImage(), 390 + cell[0] * CELL,
	                75 + cell[1] * CELL, CELL, CELL, this);
		}		
    }
    
    // gameBoard에 저장된 숫자에 따라 알맞은 색깔의 블럭 이미지를 불러온다.
    // 만약 알 수 없는 값이 들어오면 오류 메시지를 콘솔에 출력하고 cyanBlock을 리턴한다.
    private Image getBlockImage(final int ordinal) {
    	if(ordinal < 1 || ordinal > 9) {
    		System.out.println("알 수 없는 BlockType.ordinal() 값입니다.");
    		return BlockImage.getTypeImageMap().get(BlockType.I);
    	}
    	
    	// int를 BlockType으로 변환
    	BlockType[] blockTypes = BlockType.values();
    	// 저장할 때 +1을 했기 때문에 -1로 값을 보정
    	return BlockImage.getTypeImageMap().get(blockTypes[ordinal - 1]);
    }
}


