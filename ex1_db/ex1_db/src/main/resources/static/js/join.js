// join.js
/*
    join.html 유효성 검사 작성.
      1. 아이디 : 3 ~ 14자, 영문/숫자/특수문자 포함 허용.
      2. 비밀번호 : 입력값(비밀번호, 비밀번호 확인)의 일치.
      3. 이름 : 필수 입력(값 존재 여부).
      4. 핸드폰 : 필수 입력(값 존재 여부).
*/
"use strict";
/*window.online = function() {
    document.querySelector("form").onsubmit = function(e){
      const idInput = document.getElementById("id");
      const pw1Input = document.getElementById("pw1");
      const pw2Input = document.getElementById("pw2");
      const nameInput = document.getElementById("name");
      const phoneInput = document.getElementById("phone");
    }
}
*/
document.addEventListener("DOMContentLoaded", () => {
  const form = document.querySelector("form");
  const idInput = document.getElementById("id");
  const pw1Input = document.getElementById("pw1");
  const pw2Input = document.getElementById("pw2");
  const nameInput = document.getElementById("name");
  const phoneInput = document.getElementById("phone");

  form.addEventListener("submit", (e) => {
    const id = idInput.value.trim();
    const pw1 = pw1Input.value;
    const pw2 = pw2Input.value;
    const name = nameInput.value.trim();
    const phone = phoneInput.value.trim();

    // 1. 아이디 : 3 ~ 14자, 영문/숫자/특수문자 포함 허용 (공백 X)
    if (id.length < 3 || id.length > 14) {
      alert("아이디는 3자 이상 14자 이하로 입력해주세요.");
      idInput.focus();
      e.preventDefault();
      return;
    }

    const idRegExp = /^[A-Za-z0-9!@#$%^&*()_+\-=\[\]{}|;':",.<>/?]+$/;
    if (!idRegExp.test(id)) {
      alert("아이디는 영문, 숫자, 특수문자만 사용할 수 있으며 공백은 사용할 수 없습니다.");
      idInput.focus();
      e.preventDefault();
      return;
    }

    // 2. 비밀번호 : 비밀번호와 비밀번호 확인 일치 + 필수
    if (pw1 === "" || pw2 === "") {
      alert("비밀번호와 비밀번호 확인을 모두 입력해주세요.");
      if (pw1 === "") pw1Input.focus();
      else pw2Input.focus();
      e.preventDefault();
      return;
    }

    if (pw1 !== pw2) {
      alert("비밀번호가 일치하지 않습니다.");
      pw2Input.focus();
      e.preventDefault();
      return;
    }

    // 3. 이름 : 필수 입력
    if (name === "") {
      alert("이름을 입력해주세요.");
      nameInput.focus();
      e.preventDefault();
      return;
    }

    // 4. 핸드폰 : 필수 입력
    if (phone === "") {
      alert("핸드폰 번호를 입력해주세요.");
      phoneInput.focus();
      e.preventDefault();
      return;
    }

    const phoneRegExp = /^[0-9\-]+$/;
    if (!phoneRegExp.test(phone)) {
      alert("핸드폰 번호는 숫자와 '-'만 입력할 수 있습니다.");
      phoneInput.focus();
      e.preventDefault();
      return;
    }

  });
});