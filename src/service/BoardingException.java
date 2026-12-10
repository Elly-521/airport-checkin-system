package service;

// 負責：成員6（登機證與登機）
// 登機失敗時丟出，訊息說明原因（例如尚未報到、已登機、登機已截止）
// 跟報到的 CheckInException 用同一種錯誤處理方式
public class BoardingException extends Exception {
    public BoardingException(String message) {
        super(message);
    }
}
