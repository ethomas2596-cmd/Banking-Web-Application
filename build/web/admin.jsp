<%-- 
    Document   : admin
    Created on : Jul 2, 2025, 10:04:16 PM
    Author     : ethomas
--%>

<%@page contentType="text/html" pageEncoding="UTF-8"%>
<%@ page import="java.util.*,SDEV425_HW4.additionalTools" %>
<!DOCTYPE html>
<% if (session.getAttribute("UMUCUserEmail") == null) {
                    // Send back to login page 
                    response.sendRedirect("login.jsp"); %>
            <% return;}%>
<html>
    <head>
        <title>SDEV425 Admin [PROD]</title>
        <meta charset="UTF-8">
        <meta name="viewport" content="width=device-width, initial-scale=1.0">
        <link href="styles.css" rel="stylesheet" type="text/css">
    <script>
        function showFormSection(value) {
            document.getElementById("create").style.display = value === "create" ? "table" : "none";
            document.getElementById("modify").style.display = value === "modify" ? "table" : "none";
            document.getElementById("remove").style.display = value === "remove" ? "table" : "none";
        }        
    </script>
        
    </head>
    <body>
        <div id="main">
            <%@include file="WEB-INF/jspf/menus.jspf" %>
            <p></p>
            <p></p>
            <h2>Manage Accounts</h2>
            <form action="manageUser" method="post" class="center" name="manForm" id="manForm">
                    <label class="center"><input type="radio" id="manageChoice"  name="manageChoice" value="create" size="20" autofocus onclick="showFormSection(this.value)">Create</label>
                    <label class="center"><input type="radio" id="manageChoice"  name="manageChoice" value="modify" size="20" autofocus onclick="showFormSection(this.value)">Modify</label>
                    <label class="center"><input type="radio" id="manageChoice"  name="manageChoice" value="remove" size="20" autofocus onclick="showFormSection(this.value)">Remove</label>
                    <p></p>
                    <table class="manSec" id="create">
                    <tr>
                        <td>Email: </td><td><input type="text"  name="emailAddress"  size="50" autofocus > </td>
                    </tr>
                    <tr>
                        <td>
                            Password: </td>
                        <td>
                            <input type="password" name="pfield" id="pfield" size="50" autocomplete="off" >
                        </td>
                    </tr>
                    <tr>
                        <td>
                            First Name: </td><td><input type="text" name="fname" size="50" autofocus ></td>
                    </tr>
                    
                    <tr>
                        <td>
                            Last Name: </td><td><input type="text" name="lname" size="50" autofocus ></td>
                    </tr>
                    
                    <tr>
                        <td>
                            City: </td><td><input type="text" name="city" size="50" autofocus ></td>
                    </tr>
                    
                    <tr>
                        <td>
                            State: </td><td><input type="text" name="state" size="50" autofocus ></td>
                    </tr>
                    <tr>
                        <td>
                            Zip: </td><td><input type="text" name="zip" size="50" autofocus ></td>
                    </tr>
                    <tr>
                        <td>
                            Card Type: </td><td><input type="text" name="cardtype" size="50" autofocus ></td>
                    </tr>
                    <tr>
                        <td>
                            Service Code: </td><td><input type="text" name="servicecode" size="50" autofocus ></td>
                    </tr>
                    <tr>
                        <td>
                            Card Number: </td><td><input type="text" name="cardnumber" size="50" autofocus ></td>
                    </tr>
                    <tr>
                        <td>
                            Expiration Date: </td><td><input type="text" name="expiredate" size="50" autofocus ></td>
                    </tr>
                    <tr>
                        <td>
                            Admin: <input type="checkbox" name="adminCheck" size="50" value="true"></td>
                    </tr>
                    <tr>
                        <td>
                            &nbsp;
                        </td>
                        <td>
                            <input type="submit" name="Submit" value="Submit">
                        </td>
                    </tr>
                </table>
                <table class="manSec" id="remove">
                    <tr>
                        <td>Email: </td><td><input type="text"  name="emailAddress"  size="30" autofocus > </td>
                    </tr>
                    <tr>
                        <td>
                            &nbsp;
                        </td>
                        <td>
                            <input type="submit" name="Submit" value="Submit">
                        </td>
                    </tr>
                 </table>
                <table class="manSec" id="modify">
                <tr>
                    <td>
                        <label>Please select a user:</label>
                        <%
                        additionalTools tools = new additionalTools();
                        List<String> usernames = tools.getUsers();
                        if (usernames != null && !usernames.isEmpty()) {
                        %>
                        <select name="m_select" onchange="this.form.submit();">
                        <% for (String name : usernames) 
                            { %>
                            <option value="<%= name %>"><%= name %></option>
                            <% }} %>
                        </select>
                    </td>
                </tr>
                </table>
                <p class="error" id="error">
                <!-- Print Error Message if any -->
                <% String e = (String) request.getAttribute("ErrorMessage");
                    if (e != null) {
                        out.print(e);
                    }%>
            </p>
            </form>
        </div>
    </body>
</html>
