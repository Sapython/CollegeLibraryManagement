$(function () {
  $('[data-autosubmit]').on('change', function () {
    $(this).closest('form').trigger('submit');
  });

  $('form[data-confirm-delete]').on('submit', function () {
    return window.confirm('Delete this item?');
  });

  $('[data-open-modal]').on('click', function (e) {
    e.preventDefault();
    $($(this).attr('data-open-modal')).addClass('open');
  });

  $('[data-edit-book]').on('click', function () {
    $('#book-edit-id').val($(this).data('id'));
    $('#book-edit-title').val($(this).data('title'));
    $('#book-edit-isbn').val($(this).data('isbn'));
    $('#book-edit-year').val($(this).data('year'));
    $('#book-edit-author').val($(this).data('author-id'));
    $('#book-edit-modal').addClass('open');
  });

  $('[data-close-modal]').on('click', function () {
    $(this).closest('.modal-backdrop').removeClass('open');
  });

  $('.modal-backdrop').on('click', function (e) {
    if (e.target === this) {
      $(this).removeClass('open');
    }
  });

  $('#book-create-modal').on('click', '[data-close-modal]', function () {
    $('#book-create-modal form')[0].reset();
  });

  $('#book-edit-modal').on('click', '[data-close-modal]', function () {
    $('#book-edit-modal form')[0].reset();
  });
});
