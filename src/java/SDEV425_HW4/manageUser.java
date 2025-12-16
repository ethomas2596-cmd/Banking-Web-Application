/*
 * To change this license header, choose License Headers in Project Properties.
 * To change this template file, choose Tools | Templates
 * and open the template in the editor.
 */
package SDEV425_HW4;

import java.io.IOException;
import java.io.PrintWriter;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import javax.crypto.spec.SecretKeySpec;
import java.io.IOException;
import java.security.spec.KeySpec;
import java.sql.PreparedStatement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javax.servlet.RequestDispatcher;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServlet;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import javax.servlet.http.HttpSession;
import org.apache.derby.jdbc.ClientDataSource;

/**
 *
 * @author jim,ethomas
 * Modified by Earl Thomas: Removed hard coded credentials and replace with ClientDataSource created in ADTools Constructor
 * Modified by Earl Thomas: Applied password encryption in DB. Authenticate will need to use encPwd() method in ADTools 
 * 
 */
public class manageUser extends HttpServlet  {

    // variables    
    private String choice="";
    private String email="";
    private String pwd="";
    private String fname="";
    private String lname="";
    private String city="";
    private String state="";
    private String zip="";
    private String cardtype="";
    private String servicecode="";
    private String cardnumber="";
    private String expirationDate="";
    private boolean admin;
    private HttpSession session;
    private final static additionalTools tools =new additionalTools();
    /**
     * Processes requests for both HTTP <code>GET</code> and <code>POST</code>
     * methods.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    protected void processRequest(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        response.setContentType("text/html;charset=UTF-8");
        try (PrintWriter out = response.getWriter()) {
            /* TODO output your page here. You may use following sample code. */
            out.println("<!DOCTYPE html>");
            out.println("<html>");
            out.println("<head>");
            out.println("<title>Servlet Authenticate</title>");
            out.println("</head>");
            out.println("<body>");
            out.println("<h1>Servlet Authenticate at " + request.getContextPath() + "</h1>");
            out.println("<h1>Account has been been created: "+email+"!</h1>");
            out.println("</body>");
            out.println("</html>");
        }
    }
     // <editor-fold defaultstate="collapsed" desc="HttpServlet methods. Click on the + sign on the left to edit the code.">
    /**
     * Handles the HTTP <code>GET</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doGet(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        session = request.getSession(true);
        List<String> list=tools.getUsers();  
        session.setAttribute("users", list);
        RequestDispatcher dispatcher = request.getRequestDispatcher("admin.jsp");
        dispatcher.forward(request, response);
    }

    /**
     * Handles the HTTP <code>POST</code> method.
     *
     * @param request servlet request
     * @param response servlet response
     * @throws ServletException if a servlet-specific error occurs
     * @throws IOException if an I/O error occurs
     */
    @Override
    protected void doPost(HttpServletRequest request, HttpServletResponse response)
            throws ServletException, IOException {
        
        this.choice=request.getParameter("manageChoice");        
        this.email = request.getParameter("emailAddress");
        // Get the post input 
        if(choice.equals("remove")){
            removeUser(email);
            request.setAttribute("ErrorMessage",email+" has been removed!");
            RequestDispatcher dispatcher = request.getRequestDispatcher("welcome.jsp");
            dispatcher.forward(request, response);
            return;        
        }
        if(choice.equals("modify")){
            String selection= request.getParameter("m_select");
            int id = Integer.parseInt(selection.split("\\|")[0]);
            boolean isAdmin=false;
            int role =tools.getRole(tools.getEmail(id));
            if(role==2){isAdmin=true;}
            
            response.setContentType("text/html;charset=UTF-8");
            request.setAttribute("emailAddress", tools.getEmail(id));
            request.setAttribute("user_id", id);
            request.setAttribute("Cardholdername", selection.split("\\|")[1]);
            request.setAttribute("CardType", tools.getCT(id));
            request.setAttribute("ServiceCode", tools.getCode(id));
            request.setAttribute("CardNumber", tools.getCardNum(id));
            request.setAttribute("expiredate", tools.getExDate(id));
            request.setAttribute("isUserAdmin",isAdmin );
            RequestDispatcher dispatcher = request.getRequestDispatcher("editAccount.jsp");
            dispatcher.forward(request, response);
        }
        if(choice.equals("update")){
            modifyUser(Integer.parseInt(request.getParameter("user_id")), request.getParameter("UserEmail"),request.getParameter("Cardholdername"), request.getParameter("ServiceCode"),request.getParameter("CardNumber"),request.getParameter("expiredate"), request.getParameter("isUserAdmin"));
            //modifyUser(Integer.parseInt(request.getParameter("user_id")), request.getParameter("UserEmail"),request.getParameter("Cardholdername"));
            response.setContentType("text/html;charset=UTF-8");
            request.setAttribute("ErrorMessage",request.getParameter("UserEmail")+" has been updated!");
            RequestDispatcher dispatcher = request.getRequestDispatcher("welcome.jsp");
            dispatcher.forward(request, response);
            return;
            }
        if(choice.equals("create")){           
        this.pwd = request.getParameter("pfield");
        this.fname = request.getParameter("fname");
        this.lname = request.getParameter("lname");
        this.city = request.getParameter("city");
        this.state = request.getParameter("state");
        this.zip = request.getParameter("zip");
        this.cardtype = request.getParameter("cardtype");
        this.servicecode = request.getParameter("servicecode");
        this.cardnumber = request.getParameter("cardnumber");
        this.expirationDate = request.getParameter("expiredate");
        this.admin = "true".equals(request.getParameter("adminCheck"));
        
        createUser(pwd);
        response.setContentType("text/html;charset=UTF-8");
        request.setAttribute("ErrorMessage",email+" has been created!");
        RequestDispatcher dispatcher = request.getRequestDispatcher("welcome.jsp");
        dispatcher.forward(request, response);
        return;

        }
        
    }

  
    /**
     * Returns a short description of the servlet.
     *
     * @return a String containing servlet description
     */
    @Override
    public String getServletInfo() {
        return "Short description";
    }// </editor-fold>

    // Method to Authenticate
    public void createUser(String pass) {
		try {
			ClientDataSource ds = tools.getDS();
			Connection conn = ds.getConnection();
                        
                        int user_id=tools.getMaxId()+1;
                        
                        byte[] salt=tools.genSalt();
                        SecretKeySpec sk = tools.encPwd(pass, salt);
                        
                        
                        String sql = "INSERT INTO SDEV_USERS (USER_ID, EMAIL, FIRSTNAME, LASTNAME, CITY, STATE, ZIP) VALUES (?, ?, ?, ?, ?, ?, ?)";
                        PreparedStatement pstmt = conn.prepareStatement(sql); 
                        pstmt.setString(1, Integer.toString(user_id));
                        pstmt.setString(2, email);
                        pstmt.setString(3, fname);
                        pstmt.setString(4, lname);
                        pstmt.setString(5, city);
                        pstmt.setString(6, state);
                        pstmt.setString(7, zip);
                        pstmt.executeUpdate();
                       
                        String sql2 = "INSERT INTO USER_INFO (USER_ID, PASSWORD, SALT, STATUS, LOGIN_ATTEMPTS, LOCKOUT_TIME, RESTORE_TIME) VALUES (?, ?, ?, ?, ?, ?, ?)";
                        PreparedStatement pstmt2 = conn.prepareStatement(sql2); 
                        pstmt2.setString(1, Integer.toString(user_id));
                        pstmt2.setString(2, Base64.getEncoder().encodeToString(sk.getEncoded()));
                        pstmt2.setString(3, Base64.getEncoder().encodeToString(salt));
                        pstmt2.setString(4, "false");
                        pstmt2.setString(5, "0");
                        pstmt2.setString(6, "");
                        pstmt2.setString(7, "");
                        pstmt2.executeUpdate();
                       
                        String sql3 = "INSERT INTO USER_ROLES (USER_ID, ROLE_ID) VALUES (?, ?)";
                        PreparedStatement pstmt3 = conn.prepareStatement(sql3); 
                        pstmt3.setString(1, Integer.toString(user_id));
                        
                        if(admin){pstmt3.setString(2, "2");}
                        else{pstmt3.setString(2, "1");}
                        pstmt3.executeUpdate();
                       
                        String sql4 = "INSERT INTO CustomerAccount (account_id, user_id, CardType, ServiceCode, CardNumber, Cardholdername, expiredate) VALUES (?, ?, ?, ?, ?, ?, ?)";
                        PreparedStatement pstmt4 = conn.prepareStatement(sql4); 
                    
                        
                        
                        pstmt4.setString(1, Integer.toString(user_id));
                        pstmt4.setString(2, Integer.toString(user_id));
                        pstmt4.setString(3, cardtype);
                        pstmt4.setString(4, servicecode);
                        pstmt4.setString(5, cardnumber);
                        pstmt4.setString(6, fname+" "+lname);
                        pstmt4.setString(7, expirationDate);
                        pstmt4.executeUpdate();
                       

		} catch (Exception e) {
			System.out.println(e);
		}
	}
    public void modifyUser(int user_id,String UserEmail,String Cardholdername,String ServiceCode,String CardNumber,String expiredate, String isAdmin){
    //public void modifyUser(int user_id,String UserEmail,String Cardholdername){
    try {
			ClientDataSource ds = tools.getDS();
			Connection conn = ds.getConnection();
			int role=1;
                        
                        if(isAdmin.equals("true")){role=2;}
                        
                        String sql = "UPDATE SDEV_USERS SET EMAIL= ? where USER_ID = ?";
                        PreparedStatement pstmt = conn.prepareStatement(sql); 
                        pstmt.setString(1, UserEmail);
                        pstmt.setString(2, Integer.toString(user_id));
                        pstmt.executeUpdate();
                        
                        String[] name=Cardholdername.split(" ");
                        String sql2 = "UPDATE SDEV_USERS SET FIRSTNAME= ? where USER_ID = ?";
                        PreparedStatement pstmt2 = conn.prepareStatement(sql2); 
                        pstmt2.setString(1, name[0]);
                        pstmt2.setString(2, Integer.toString(user_id));
                        pstmt2.executeUpdate();
                        
                        String sql3 = "UPDATE SDEV_USERS SET LASTNAME= ? where USER_ID = ?";
                        PreparedStatement pstmt3 = conn.prepareStatement(sql2); 
                        pstmt3.setString(1, name[1]);
                        pstmt3.setString(2, Integer.toString(user_id));
                        pstmt3.executeUpdate();
                        
                        String sql4 = "UPDATE CUSTOMERACCOUNT SET SERVICECODE= ? where USER_ID = ?";
                        PreparedStatement pstmt4 = conn.prepareStatement(sql4); 
                        pstmt4.setString(1, ServiceCode);
                        pstmt4.setString(2, Integer.toString(user_id));
                        pstmt4.executeUpdate();
                       
                        String sql5 = "UPDATE CUSTOMERACCOUNT SET CardNumber= ? where USER_ID = ?";
                        PreparedStatement pstmt5 = conn.prepareStatement(sql5); 
                        pstmt5.setString(1, CardNumber);
                        pstmt5.setString(2, Integer.toString(user_id));
                        pstmt5.executeUpdate();
                        
                        String sql6 = "UPDATE CUSTOMERACCOUNT SET EXPIREDATE= ? where USER_ID = ?";
                        PreparedStatement pstmt6 = conn.prepareStatement(sql6); 
                        pstmt6.setString(1, expiredate);
                        pstmt6.setString(2, Integer.toString(user_id));
                        pstmt6.executeUpdate();
                        
                        String sql7 = "UPDATE USER_ROLES SET ROLE_ID= ? where USER_ID = ?";
                        PreparedStatement pstmt7 = conn.prepareStatement(sql7); 
                        pstmt7.setString(1, Integer.toString(role));
                        pstmt7.setString(2, Integer.toString(user_id));
                        pstmt7.executeUpdate();

		} catch (Exception e) {
			System.out.println(e);
		}
    }
    public void removeUser(String email) {
		try {
			ClientDataSource ds = tools.getDS();
			Connection conn = ds.getConnection();
			
                        int user_id=tools.getID(email);

                        String sql = "Delete FROM USER_INFO where USER_ID = ?";
                        PreparedStatement pstmt = conn.prepareStatement(sql); 
                        pstmt.setString(1, Integer.toString(user_id));
                        pstmt.executeUpdate();
                       
                        String sql2 = "Delete FROM USER_ROLES where USER_ID = ?";
                        PreparedStatement pstmt2 = conn.prepareStatement(sql2); 
                        pstmt2.setString(1, Integer.toString(user_id));
                        pstmt2.executeUpdate();
                       
                        String sql3 = "Delete FROM CustomerAccount where USER_ID = ?";
                        PreparedStatement pstmt3 = conn.prepareStatement(sql3); 
                        pstmt3.setString(1, Integer.toString(user_id));
                        pstmt3.executeUpdate();
                       
                        String sql4 = "Delete FROM SDEV_USERS where USER_ID = ?";
                        PreparedStatement pstmt4 = conn.prepareStatement(sql4); 
                        pstmt4.setString(1, Integer.toString(user_id));
                        pstmt4.executeUpdate();


		} catch (Exception e) {
			System.out.println(e);
		}
	}

}
