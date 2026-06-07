package il.cshaifasweng.OCSFMediatorExample.entities;

import java.io.Serializable;

public class GameMessage implements Serializable {

    private static final long serialVersionUID = 1L;

    public enum Type {
        WAITING_FOR_PLAYER,
        START_GAME,
        MOVE,
        UPDATE_BOARD,
        INVALID_MOVE,
        GAME_OVER,
        TIE,
        DISCONNECT
    }

    private Type type;
    private int row;
    private int col;
    private char symbol;
    private char currentTurn;
    private char winner;
    private char[][] board;
    private String text;

    public GameMessage(Type type) {
        this.type = type;
    }

    public GameMessage(Type type, int row, int col) {
        this.type = type;
        this.row = row;
        this.col = col;
    }

    public Type getType() {
        return type;
    }

    public void setType(Type type) {
        this.type = type;
    }

    public int getRow() {
        return row;
    }

    public void setRow(int row) {
        this.row = row;
    }

    public int getCol() {
        return col;
    }

    public void setCol(int col) {
        this.col = col;
    }

    public char getSymbol() {
        return symbol;
    }

    public void setSymbol(char symbol) {
        this.symbol = symbol;
    }

    public char getCurrentTurn() {
        return currentTurn;
    }

    public void setCurrentTurn(char currentTurn) {
        this.currentTurn = currentTurn;
    }

    public char getWinner() {
        return winner;
    }

    public void setWinner(char winner) {
        this.winner = winner;
    }

    public char[][] getBoard() {
        return board;
    }

    public void setBoard(char[][] board) {
        this.board = board;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }
}