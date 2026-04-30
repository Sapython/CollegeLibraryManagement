<%@ page contentType="text/html; charset=UTF-8" pageEncoding="UTF-8" %>
<%@ taglib prefix="c" uri="jakarta.tags.core" %>
<!doctype html>
<html>
<head>
  <meta charset="utf-8">
  <title>Books</title>
  <link rel="stylesheet" href="${pageContext.request.contextPath}/css/app.css">
</head>
<body>
<div class="shell">
<c:set var="activePage" value="books" />
<c:set var="actionLabel" value="New Book" />
<c:set var="actionModal" value="#book-create-modal" />
<%@ include file="fragments/nav.jspf" %>

<c:if test="${param.error == 'integrity'}">
  <div class="panel">Save failed. Check for duplicate values.</div>
</c:if>

<form method="get" action="/books" class="panel toolbar">
    <input type="text" name="q" value="${q}" placeholder="Search title, ISBN, author">
    <select name="authorId" data-autosubmit>
    <option value="">All authors</option>
    <c:forEach items="${authors}" var="author">
      <option value="${author.id}" ${authorId == author.id ? 'selected' : ''}>${author.name}</option>
    </c:forEach>
    </select>
    <select name="sort" data-autosubmit>
    <option value="title" ${sort == 'title' ? 'selected' : ''}>Title</option>
    <option value="isbn" ${sort == 'isbn' ? 'selected' : ''}>ISBN</option>
    <option value="year" ${sort == 'year' ? 'selected' : ''}>Year</option>
    <option value="author" ${sort == 'author' ? 'selected' : ''}>Author</option>
    </select>
    <select name="dir" data-autosubmit>
    <option value="asc" ${dir == 'asc' ? 'selected' : ''}>Asc</option>
    <option value="desc" ${dir == 'desc' ? 'selected' : ''}>Desc</option>
    </select>
  <button type="submit">Apply</button>
</form>

<div class="panel">
<table>
  <thead>
  <tr>
    <th>Title</th>
    <th>ISBN</th>
    <th>Year</th>
    <th>Author</th>
    <th>Actions</th>
  </tr>
  </thead>
  <tbody>
  <c:forEach items="${books}" var="book">
    <tr>
      <td>${book.title}</td>
      <td>${book.isbn}</td>
      <td>${book.publishedYear}</td>
      <td>
        <c:choose>
          <c:when test="${book.author != null}">${book.author.name}</c:when>
          <c:otherwise>Unassigned</c:otherwise>
        </c:choose>
      </td>
      <td>
        <div class="actions">
        <button type="button" class="secondary" data-edit-book
                data-id="${book.id}"
                data-title="${book.title}"
                data-isbn="${book.isbn}"
                data-year="${book.publishedYear}"
                data-author-id="${book.author != null ? book.author.id : ''}">Edit</button>
        <form method="post" action="/books/delete" data-confirm-delete>
          <input type="hidden" name="id" value="${book.id}">
          <button type="submit" class="secondary">Delete</button>
        </form>
        </div>
      </td>
    </tr>
  </c:forEach>
  </tbody>
</table>
</div>

<div class="modal-backdrop" id="book-create-modal">
  <div class="modal">
    <div class="modal-head">
      <h2>Add book</h2>
      <button type="button" class="modal-close" data-close-modal>&times;</button>
    </div>
    <form method="post" action="/books">
      <div class="form-row">
        <input type="text" name="title" placeholder="Title">
        <input type="text" name="isbn" placeholder="ISBN">
        <input type="number" name="publishedYear" placeholder="Year">
        <select name="authorId">
          <option value="">No author</option>
          <c:forEach items="${authors}" var="author">
            <option value="${author.id}">${author.name}</option>
          </c:forEach>
        </select>
        <button type="submit">Save</button>
      </div>
    </form>
  </div>
</div>

<div class="modal-backdrop" id="book-edit-modal">
  <div class="modal">
    <div class="modal-head">
      <h2>Edit book</h2>
      <button type="button" class="modal-close" data-close-modal>&times;</button>
    </div>
    <form method="post" action="/books">
      <input type="hidden" name="id" id="book-edit-id" value="">
      <div class="form-row">
        <input type="text" name="title" id="book-edit-title" placeholder="Title">
        <input type="text" name="isbn" id="book-edit-isbn" placeholder="ISBN">
        <input type="number" name="publishedYear" id="book-edit-year" placeholder="Year">
        <select name="authorId" id="book-edit-author">
          <option value="">No author</option>
          <c:forEach items="${authors}" var="author">
            <option value="${author.id}">${author.name}</option>
          </c:forEach>
        </select>
        <button type="submit">Update</button>
      </div>
    </form>
  </div>
</div>
 </div>
<script src="${pageContext.request.contextPath}/webjars/jquery/3.7.1/jquery.min.js"></script>
<script src="${pageContext.request.contextPath}/js/app.js"></script>
</body>
</html>
