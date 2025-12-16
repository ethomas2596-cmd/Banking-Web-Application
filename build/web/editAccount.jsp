<%-- 
    Document   : account
    Created on : Nov 7, 2015, 10:49:40 AM
    Author     : jim
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<!DOCTYPE html>
<% if (session.getAttribute("UMUCUserEmail") == null) {
                    // Send back to login page 
                    response.sendRedirect("login.jsp"); %>
            <% return;} 
            else {%>
            <%-- Gather the data from the servlet--%>
            <% String emailAddress = (String) request.getAttribute("emailAddress");%>  
            <% String user_id = (String) request.getAttribute("user_id").toString();%>  
            <% String Cardholdername = (String) request.getAttribute("Cardholdername");%>  
            <% String CardType = (String) request.getAttribute("CardType");%>  
            <% String ServiceCode = (String) request.getAttribute("ServiceCode");%>  
            <% String CardNumber = (String) request.getAttribute("CardNumber");%>  
            <% String expiredate = (String) request.getAttribute("expiredate").toString();%> 
            <% boolean isUserAdmin = (boolean) request.getAttribute("isUserAdmin");%> 
 <html>
    <head>
        <meta http-equiv="Content-Type" content="text/html; charset=UTF-8">
        <link href="styles.css" rel="stylesheet" type="text/css">
        <title>Edit Account</title>
    </head>
    <body>
        <div id="main">
            <%@include file="WEB-INF/jspf/menus.jspf" %>
            <p></p>
            <p></p>

            <h3>Edit Account Data</h3>

             
          
            <form action="manageUser" method="post" onsubmit="">
                <table class="center">
                    <tr>
                    <td>Email: </td>
                    <td><input type="text"  name="emailAddress"  value="<%= emailAddress%>" size="50" > </td>
                    </tr>
                    <tr>
                     <td> User ID: </td>
                     <td><input type="text" name="user_id" value="<%= user_id%>" size="50" style="background-color: lightgray" readOnly></td>
                    </tr>
                    <tr>
                     <td> Card Holder Name: </td>
                     <td><input type="text" name="Cardholdername" value="<%= Cardholdername%>" size="50" ></td>
                    </tr>
                     <tr>
                     <td> Card Type: </td>
                     <td><input type="text" name="CardType" 
                                value="<%= CardType%>" size="50" ></td>
                    </tr>
                     <tr>
                     <td> Service Code: </td>
                     <td><input type="text" name="ServiceCode"  value="<%= ServiceCode%>" size="50" ></td>
                    </tr>
                    <tr>
                     <td> Card Number: </td>
                     <td><input type="text" name="CardNumber" value="<%= CardNumber%>" size="50" ></td>
                    </tr>
                     <tr>
                     <td> Expire Date: </td>
                     <td><input type="text" name="expiredate" value="<%= expiredate%>" size="50" ></td>
                    </tr>
                    <tr>
                        <td>
                            Admin: <input type="checkbox" name="adminCheck" size="50" checked="<%= isUserAdmin%>" value="<%= isUserAdmin%>"></td>
                    </tr>
                    <tr>
                        <td>
                            &nbsp;
                            <input type="hidden" name="manageChoice" value="update">

                        </td>
                        <td>
                            <input type="submit" name="Submit" value="Submit">
                        </td>
                    </tr>
                </table>
            </form>
            <% }%>
        </div>
    </body>
</html>
