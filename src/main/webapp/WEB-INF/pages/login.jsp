<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<t:pageTemplate pageTitle="Login">
    <div class="row justify-content-center">
        <div class="col-md-7 col-lg-5">
            <h1 class="display-6 fw-bold mb-4">Login</h1>
            <c:if test="${not empty message}">
                <div class="alert alert-danger" role="alert"><c:out value="${message}" /></div>
            </c:if>
            <div class="card border-0 shadow-sm">
                <div class="card-body p-4">
                    <form method="POST" action="<c:url value='/j_security_check' />">
                        <div class="mb-3">
                            <label class="form-label" for="j_username">Username</label>
                            <input class="form-control" id="j_username" name="j_username"
                                   autocomplete="username" required>
                        </div>
                        <div class="mb-4">
                            <label class="form-label" for="j_password">Password</label>
                            <input class="form-control" type="password" id="j_password" name="j_password"
                                   autocomplete="current-password" required>
                        </div>
                        <button class="btn btn-primary btn-lg" type="submit">Sign in</button>
                    </form>
                </div>
            </div>
        </div>
    </div>
</t:pageTemplate>
