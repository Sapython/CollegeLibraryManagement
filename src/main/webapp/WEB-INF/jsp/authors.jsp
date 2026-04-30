<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html>
<head>
  <meta charset="utf-8">
  <title>Authors</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="shell">
<c:set var="activePage" value="authors" />
<c:set var="actionLabel" value="New Author" />
<c:set var="actionModal" value="#author-modal" />
<%@ include file="fragments/nav.jspf" %>

<c:if test="${param.error == 'integrity'}">
  <div class="panel">Save failed. Check for duplicate values.</div>
</c:if>

<form method="get" action="/authors" class="panel toolbar">
  <input type="text" name="q" value="${q}" placeholder="Search name or country">
  <button type="submit">Apply</button>
</form>

<c:if test="${authorForm.id != null}">
  <form method="post" action="/authors" class="panel">
    <h2>Edit author</h2>
    <input type="hidden" name="id" value="${authorForm.id}">
    <div class="form-row">
      <input type="text" name="name" value="${authorForm.name}" placeholder="Name">
      <input type="text" name="country" value="${authorForm.country}" placeholder="Country">
      <button type="submit">Update</button>
    </div>
  </form>
</c:if>

<div class="panel">
<table>
  <thead>
  <tr>
    <th>Name</th>
    <th>Country</th>
    <th>Actions</th>
  </tr>
  </thead>
  <tbody>
  <c:forEach items="${authors}" var="author">
    <tr>
      <td>${author.name}</td>
      <td>${author.country}</td>
      <td>
        <div class="actions">
        <a href="/authors/edit?id=${author.id}">Edit</a>
        <form method="post" action="/authors/delete" data-confirm-delete>
          <input type="hidden" name="id" value="${author.id}">
          <button type="submit" class="secondary">Delete</button>
        </form>
        </div>
      </td>
    </tr>
  </c:forEach>
  </tbody>
</table>
</div>

<div class="modal-backdrop" id="author-modal">
  <div class="modal">
    <div class="modal-head">
      <h2>Add author</h2>
      <button type="button" class="modal-close" data-close-modal>&times;</button>
    </div>
    <form method="post" action="/authors">
      <input type="hidden" name="id" value="">
      <div class="form-row">
        <input type="text" name="name" placeholder="Name">
        <input type="text" name="country" placeholder="Country">
        <button type="submit">Save</button>
      </div>
    </form>
  </div>
</div>
</div>
<script src="${pageContext.request.contextPath}/webjars/jquery/3.7.1/jquery.min.js"></script>
<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
