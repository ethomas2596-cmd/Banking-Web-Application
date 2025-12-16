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
public class Authenticate extends HttpServlet  {

    // variables    
    private static String username;
    private static String pword;
    private Boolean isValid;
    private static int user_id;
    private static String salt;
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
            out.println("<h1>Results are " + username + "," + isValid + "</h1>");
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
        processRequest(request, response);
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

        // Get the post input 
        this.username = request.getParameter("emailAddress");
        this.pword = request.getParameter("pfield");
        this.isValid = validate(this.username, this.pword);
        boolean locked=tools.getStatus(user_id);
        boolean isAdmin=false;
        DateTimeFormatter formatter=DateTimeFormatter.ofPattern("MM-dd-yyyy HH:mm:ss");
         response.setContentType("text/html;charset=UTF-8");
        // Set the session variable
        if (isValid) {
            if(locked){
                LocalDateTime lock_time=LocalDateTime.parse(tools.getLockoutTime(user_id),formatter);
                LocalDateTime restore_time=LocalDateTime.parse(tools.getRestoreTime(user_id),formatter);
                if(lock_time.compareTo(restore_time)<0){
                    formatter=DateTimeFormatter.ofPattern("hh:mm:ss a (MM-dd-yyyy)");
                    request.setAttribute("ErrorMessage", "Account locked. Please try again at "+restore_time.format(formatter));
                }
                else{
                    tools.unlockAccount(user_id);
                    // Create a session object if it is already not  created.
                    session = request.getSession(true);
                    session.setAttribute("UMUCUserEmail", username);         
                    session.setAttribute("UMUCUserID", user_id);
            
                     // Send to the Welcome JSP page 
                    int role = tools.getRole(username);
                    isAdmin = (role == 2) ? true : false;
                    session.setAttribute("isAdmin", isAdmin);
                    RequestDispatcher dispatcher = request.getRequestDispatcher("welcome.jsp");
                    dispatcher.forward(request, response);
                }
            }
            else{
                    int role = tools.getRole(username);
                    // Create a session object if it is already not  created.
                    session = request.getSession(true);
                    session.setAttribute("UMUCUserEmail", username);         
                    session.setAttribute("UMUCUserID", user_id);
                    isAdmin = (role == 2) ? true : false;
                    session.setAttribute("isAdmin", isAdmin);
                     // Send to the Welcome JSP page              
            
                    RequestDispatcher dispatcher = request.getRequestDispatcher("welcome.jsp");
                    dispatcher.forward(request, response);
            }
        } else {
            // Not a valid login
            // refer them back to the Login screen
            if(locked){
                LocalDateTime lock_time=LocalDateTime.parse(tools.getLockoutTime(user_id),formatter);
                LocalDateTime restore_time=LocalDateTime.parse(tools.getRestoreTime(user_id),formatter);
                if(lock_time.compareTo(restore_time)>=0){
                    tools.unlockAccount(user_id);
                    request.setAttribute("ErrorMessage", "Invalid Username or Password. Try again or contact your administrator.");
                }
                else{
                    formatter=DateTimeFormatter.ofPattern("hh:mm:ss a (MM-dd-yyyy)");
                    request.setAttribute("ErrorMessage", "Account locked. Please try again at "+restore_time.format(formatter));
                }
            }
            else{
            request.setAttribute("ErrorMessage", "Invalid Username or Password. Try again or contact your administrator.");
            }
            RequestDispatcher dispatcher = request.getRequestDispatcher("login.jsp");
            dispatcher.forward(request, response);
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
    public static boolean validate(String name, String pass) {
		boolean status = false;
                
		try {
			ClientDataSource ds = tools.getDS();
			Connection conn = ds.getConnection();
			String sql = "select userin.USER_ID,userin.EMAIL, info.PASSWORD, info.SALT from USER_INFO info " +
					"join SDEV_USERS userin on info.USER_ID=userin.USER_ID where userin.EMAIL= ?";
			PreparedStatement pstmt = conn.prepareStatement(sql);
			pstmt.setString(1, username);
			ResultSet rs = pstmt.executeQuery();
			while (rs.next()) {
                            user_id=rs.getInt("USER_ID");
                            String dbPwd=rs.getString("PASSWORD");
                            salt=rs.getString("SALT");
                            byte[] saltBytes = Base64.getDecoder().decode(salt);
                            SecretKeySpec sk = tools.encPwd(pword, saltBytes);
                            String encPwd = Base64.getEncoder().encodeToString(sk.getEncoded());
                            if(dbPwd.equals(encPwd)){
                                tools.loginUpdate(user_id,"reset");
				status=true;
				}
                            else{
                                tools.loginUpdate(user_id,"inc");
                                int attempts=tools.getLogins(user_id);
                                if (attempts>5){tools.lockAccount(user_id);}
                            }

				// Set to true if userid/password match

			}

		} catch (Exception e) {
			System.out.println(e);
		}
		return status;
	}

}
