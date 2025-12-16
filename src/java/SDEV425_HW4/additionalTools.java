/**
 *
 * @author ethomas
 * Created: 6/1/2025
 * Modified: 7/2/2025
 * SDEV 425
 * UMGC
 */
package SDEV425_HW4;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.security.SecureRandom;
import java.security.spec.KeySpec;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.logging.*;
import org.apache.derby.jdbc.ClientDataSource;


public class additionalTools {
    private static Logger log =  Logger.getLogger(additionalTools.class.getName());
    FileHandler fileHandler = null;
    private ClientDataSource ds;
    final String LOG_PATH="C:\\Users\\Earl\\Downloads\\SDEV425_HW4\\SDEV425_HW4\\logs";

    public additionalTools(){
        genADLog();
        ds = new ClientDataSource();
        ds.setDatabaseName("SDEV425");
        ds.setServerName("localhost");
        ds.setPortNumber(1527);
        ds.setUser("ethom");
        ds.setPassword("Lopsop105!");
        ds.setDataSourceName("jdbc:derby");
        testConn();
    }

    /**
     * Validates database credentials
     * @return boolean res
     */
    public boolean testConn(){
        log.setUseParentHandlers(false);
        log.log(Level.INFO,"Testing database credentials...");
        boolean res=false;
        try {
            Connection conn = ds.getConnection();
            conn.close();

            log.log(Level.INFO,"["+ds.getUser()+"]Connection Successful");
            System.out.println("Connection Successful!");
            res=true;
        }
        catch(SQLException e){
            log.log(Level.SEVERE, e.getMessage(), e);
            System.err.println(e.getMessage());
        }
        return res;
    }
    public ClientDataSource getDS(){return ds;}
    /**
     * Generates log file for method execution in additionalTools class
     */
    public void genADLog() {
        try {
            log.setUseParentHandlers(false);
            fileHandler = new FileHandler(LOG_PATH + "\\adTools.log", true);
            fileHandler.setLevel(Level.ALL);
            fileHandler.setFormatter(new SimpleFormatter() {
                private static final String pattern = "HH:mm:ss";

                @Override
                public synchronized String format(LogRecord record) {
                    Date date = new Date(record.getMillis());
                    String time = new SimpleDateFormat(pattern).format(date);
                    String dateStr = new SimpleDateFormat("MM/dd/yyyy").format(date);
                    return String.format(
                            "%s[%s] %s: %s%n",
                            record.getLevel(),
                            time,
                            dateStr,
                            record.getMessage()
                    );
                }
            });
            log.addHandler(fileHandler);
        }
        catch (IOException io){
            System.err.println(io.getMessage());
            log.log(Level.SEVERE, io.getMessage(), io);
        }
    }

    /**
     * Encrypts password with salt.
     * @param password
     * @param salt
     * @return SecretKeySpec sk
     * @throws Exception
     */
    public SecretKeySpec encPwd(String password, byte[] salt) throws Exception {
        log.setUseParentHandlers(false);
        log.log(Level.INFO,"Encryption method has started");
        SecretKeySpec sk=null;
        SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
        KeySpec spec = new PBEKeySpec(password.toCharArray(), salt, 10000, 256);
        byte[] bytes = factory.generateSecret(spec).getEncoded();
        sk=new SecretKeySpec(bytes, "AES");
        log.log(Level.INFO,"Encryption method completed.");
        return sk;
    }
    public static byte[] genSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[16]; // 128-bit salt
        random.nextBytes(salt);
        return salt;
    }
    public int getID(String email){
        int id=0;
        try{
        Connection conn = ds.getConnection();
			String sql = "select USER_ID from SDEV_USERS where EMAIL=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, email);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            id=rs.getInt("USER_ID");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return id;
    }
    public int getRole(String email){
        int id=0;
        try{
        Connection conn = ds.getConnection();
                        int user_id=getID(email);
			String sql = "select ROLE_ID from USER_ROLES where USER_ID=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            id=rs.getInt("ROLE_ID");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return id;
    }
    public int getLogins(int user_id){
        int attempts=0;
        try{
        Connection conn = ds.getConnection();
			String sql = "select LOGIN_ATTEMPTS from USER_INFO where user_id=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            attempts=rs.getInt("LOGIN_ATTEMPTS");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return attempts;
    }
    public boolean getStatus(int user_id){
        boolean res=false;
        try{
        Connection conn = ds.getConnection();
			String sql = "select status from user_info where user_id=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            res=rs.getBoolean("STATUS");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return res;
    }
    public int getMaxId(){
        int id=0;
        try{
        Connection conn = ds.getConnection();
			String sql = "select MAX(USER_ID) as MAX_INT from SDEV_USERS";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            id=rs.getInt("MAX_INT");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return id;
    }
    public int getAccId(int user_id){
        int id=0;
        try{
        Connection conn = ds.getConnection();
			String sql = "select ACCOUNT_ID from CUSTOMERACCOUNT where USER_ID=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
                        pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            id=rs.getInt("ACCOUNT_ID");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return id;
    }
    public String getEmail(int user_id){
        String email="";
        try{
        Connection conn = ds.getConnection();
			String sql = "select EMAIL from SDEV_USERS where USER_ID=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
                        pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            email=rs.getString("EMAIL");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return email;
    }
    public String getName(int user_id){
        String name="";
        try{
        Connection conn = ds.getConnection();
			String sql = "select FIRSTNAME,LASTNAME from SDEV_USERS where USER_ID=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
                        pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            String fname=rs.getString("FIRSTNAME");
                            String lname=rs.getString("LASTNAME");
                            name=fname+" "+lname;
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return name;
    }
    public String getCT(int user_id){
        String ct="";
        try{
        Connection conn = ds.getConnection();
			String sql = "select CARDTYPE from CUSTOMERACCOUNT where USER_ID=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
                        pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            ct=rs.getString("CARDTYPE");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return ct;
    }
    public String getCode(int user_id){
        String code="";
        try{
        Connection conn = ds.getConnection();
			String sql = "select SERVICECODE from CUSTOMERACCOUNT where USER_ID=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
                        pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            code=rs.getString("SERVICECODE");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return code;
    }
    public String getCardNum(int user_id){
        String num="";
        try{
        Connection conn = ds.getConnection();
			String sql = "select CARDNUMBER from CUSTOMERACCOUNT where USER_ID=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
                        pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            num=rs.getString("CARDNUMBER");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return num;
    }
    public String getExDate(int user_id){
        String date="";
        try{
        Connection conn = ds.getConnection();
			String sql = "select EXPIREDATE from CUSTOMERACCOUNT where USER_ID=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
                        pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            date=rs.getString("EXPIREDATE");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return date;
    }
    public List<String> getUsers(){
        List<String> users=new ArrayList<>();
        try{
         Connection conn = ds.getConnection();
			String sql = "SELECT USER_ID, FIRSTNAME,LASTNAME FROM SDEV_USERS";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            int id=rs.getInt("USER_ID");
                            String fname=rs.getString("FIRSTNAME");
                            String lname=rs.getString("LASTNAME");
                            String entry=Integer.toString(id)+"| "+fname+" "+lname;
                            users.add(entry);
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return users;
    }
    public String getLockoutTime(int user_id){
        String restore_time="";
        try{
        Connection conn = ds.getConnection();
			String sql = "select lockout_time from user_info where user_id=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            restore_time=rs.getString("LOCKOUT_TIME");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return restore_time;
    }
    public String getRestoreTime(int user_id){
        String restore_time="";
        try{
        Connection conn = ds.getConnection();
			String sql = "select restore_time from user_info where user_id=?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, Integer.toString(user_id));
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            restore_time=rs.getString("RESTORE_TIME");
                        }
        }               
        catch (Exception e) {
			System.out.println(e);
        }
        return restore_time;
    }
    public void loginUpdate(int user_id, String type){
        int attempts=getLogins(user_id);
        try{
        Connection conn = ds.getConnection();

        switch(type){
            case "inc": {
                attempts=attempts+1;
                break;
            }
            case "reset": {
                attempts=0;
                break;
            }
        }
            String sql="UPDATE USER_INFO SET LOGIN_ATTEMPTS = ? WHERE user_id = ?";            
	    PreparedStatement pstmt = conn.prepareStatement(sql); 
            pstmt.setString(1, Integer.toString(attempts));
            pstmt.setString(2, Integer.toString(user_id));
            pstmt.executeUpdate();
        }               
        catch (Exception e) {
			System.out.println(e);
        }
    }
    public void lockAccount(int user_id){
        LocalDateTime now=LocalDateTime.now();
        LocalDateTime unlock=now.minusMinutes(30);
        String lockout_time=unlock.format(DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss"));
        String restore_time=now.format(DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss"));
        try{
        Connection conn = ds.getConnection();
            String sql = "UPDATE USER_INFO SET status = ? WHERE user_id = ?";
	    PreparedStatement pstmt = conn.prepareStatement(sql); 
            pstmt.setString(1, "TRUE");
            pstmt.setString(2, Integer.toString(user_id));
            pstmt.executeUpdate();
            
            String sql2="UPDATE USER_INFO SET lockout_time = ? WHERE user_id = ?";
            PreparedStatement pstmt2 = conn.prepareStatement(sql2); 
            pstmt2.setString(1, lockout_time);
            pstmt2.setString(2, Integer.toString(user_id));
            pstmt2.executeUpdate();
            
            String sql3="UPDATE USER_INFO SET restore_time = ? WHERE user_id = ?";
            PreparedStatement pstmt3 = conn.prepareStatement(sql3); 
            pstmt3.setString(1, restore_time);
            pstmt3.setString(2, Integer.toString(user_id));
            pstmt3.executeUpdate();
        }               
        catch (Exception e) {
			System.out.println(e);
        }
    }
    public void unlockAccount(int user_id){
        try{
        Connection conn = ds.getConnection();
            String sql = "UPDATE USER_INFO SET status = ? WHERE user_id = ?";
	    PreparedStatement pstmt = conn.prepareStatement(sql); 
            pstmt.setString(1, "FALSE");
            pstmt.setString(2, Integer.toString(user_id));
            pstmt.executeUpdate();
            
            String sql2="UPDATE USER_INFO SET lockout_time = ? WHERE user_id = ?";
            PreparedStatement pstmt2 = conn.prepareStatement(sql2); 
            pstmt2.setString(1, "");
            pstmt2.setString(2, Integer.toString(user_id));
            pstmt2.executeUpdate();
            
            String sql3="UPDATE USER_INFO SET restore_time = ? WHERE user_id = ?";
            PreparedStatement pstmt3 = conn.prepareStatement(sql3); 
            pstmt3.setString(1, "");
            pstmt3.setString(2, Integer.toString(user_id));
            pstmt3.executeUpdate();
            
            String sql4="UPDATE USER_INFO SET login_attempts = ? WHERE user_id = ?";
            PreparedStatement pstmt4 = conn.prepareStatement(sql4); 
            pstmt4.setString(1,"0");
            pstmt4.setString(2, Integer.toString(user_id));
            pstmt4.executeUpdate();
        }               
        catch (Exception e) {
			System.out.println(e);
        }
    }
}