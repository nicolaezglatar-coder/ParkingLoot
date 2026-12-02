<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="t" tagdir="/WEB-INF/tags" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<%@ taglib prefix="fn" uri="jakarta.tags.functions" %>
<t:pageTemplate pageTitle="Add User">
    <div class="row justify-content-center">
        <div class="col-lg-7 col-xl-6">
            <h1 class="display-6 fw-bold mb-4">Add User</h1>
            <c:if test="${not empty formError}">
                <div class="alert alert-danger" role="alert"><c:out value="${formError}" /></div>
            </c:if>
            <div class="card border-0 shadow-sm">
                <div class="card-body p-4">
                    <form class="needs-validation" novalidate method="POST"
                          action="${pageContext.request.contextPath}/AddUser">
                        <div class="mb-3">
                            <label class="form-label" for="username">Username</label>
                            <input class="form-control" id="username" name="username"
                                   value="${fn:escapeXml(formUsername)}" maxlength="100" required>
                            <div class="invalid-feedback">Enter a username.</div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label" for="email">Email</label>
                            <input class="form-control" type="email" id="email" name="email"
                                   value="${fn:escapeXml(formEmail)}" maxlength="100" required>
                            <div class="invalid-feedback">Enter a valid email address.</div>
                        </div>
                        <div class="mb-3">
                            <label class="form-label" for="password">Password</label>
                            <input class="form-control" type="password" id="password" name="password"
                                   autocomplete="new-password" maxlength="255" required>
                            <div class="invalid-feedback">Enter a password.</div>
                        </div>
                        <fieldset class="mb-4">
                            <legend class="fs-6">User groups</legend>
                            <c:forEach var="group" items="${userGroups}">
                                <div class="form-check">
                                    <input class="form-check-input" type="checkbox" id="group-${group}"
                                           name="user_groups" value="${group}"
                                           ${not empty selectedGroups and selectedGroups.contains(group) ? 'checked' : ''}>
                                    <label class="form-check-label" for="group-${group}">${group}</label>
                                </div>
                            </c:forEach>
                        </fieldset>
                        <div class="d-flex gap-2">
                            <button class="btn btn-primary btn-lg" type="submit">Save</button>
                            <a class="btn btn-outline-secondary btn-lg"
                               href="${pageContext.request.contextPath}${pageContext.request.isUserInRole('READ_USERS') ? '/Users' : '/'}">Cancel</a>
                        </div>
                    </form>
                </div>
            </div>
        </div>
    </div>
</t:pageTemplate>
