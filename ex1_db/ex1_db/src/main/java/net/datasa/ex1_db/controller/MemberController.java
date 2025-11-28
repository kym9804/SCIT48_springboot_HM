package net.datasa.ex1_db.controller;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.CookieValue;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;
import lombok.extern.slf4j.Slf4j;
import net.datasa.ex1_db.domain.dto.MemberDTO;
import net.datasa.ex1_db.service.MemberService;

@Slf4j
@Controller
@RequestMapping("member")
public class MemberController {

    @Autowired
    private MemberService ms;

    /* 
     * 1. 회원가입
     */
    @GetMapping("join")
    public String join() {
        return "member/join";
    }

    @PostMapping("join")
    public String join(@RequestParam("id") String id,
                       @RequestParam("name") String name,
                       @RequestParam("pw1") String pw1,
                       @RequestParam("pw2") String pw2,
                       @RequestParam("phone") String phone,
                       Model model) {

        // 1. 필수값 체크
        if (id == null || id.isBlank()
                || name == null || name.isBlank()
                || pw1 == null || pw1.isBlank()
                || pw2 == null || pw2.isBlank()
                || phone == null || phone.isBlank()) {

            model.addAttribute("msg", "모든 필수 항목을 입력해주세요.");
            return "member/join";
        }

        // 2. 비밀번호 일치 여부 체크
        if (!pw1.equals(pw2)) {
            model.addAttribute("msg", "비밀번호가 서로 일치하지 않습니다.");
            return "member/join";
        }

        // 3. MemberDTO 생성
        MemberDTO dto = MemberDTO.builder()
                .id(id)
                .pw(pw1)
                .name(name)
                .phone(phone)
                .build();

        // 4. 서비스 호출해서 저장 (중복 ID 체크 포함)
        boolean result = ms.save(dto);

        if (!result) {
            // save()에서 false가 오면 ID 중복
            model.addAttribute("msg", "이미 사용 중인 아이디입니다.");
            return "member/join";
        }

        // 5. 성공 시 홈 화면으로 이동
        // (메시지는 redirect면 1회성 출력하려면 RedirectAttributes 쓰는 게 정석이지만,
        //  지금은 단순히 redirect만 처리)
        return "redirect:/";
    }

    /* 
     * 2. 로그인 / 로그아웃
     */

    @GetMapping("login")
    public String login(@CookieValue(value = "loginId", defaultValue = "", required = false) String loginId,
                        Model model) {

        // 쿠키에 loginId가 있으면 input 기본값으로 쓰기 위해 모델에 담음
        model.addAttribute("loginId", loginId);

        return "member/loginForm";
    }

    @PostMapping("login")
    public String login(@RequestParam("id") String id,
                        @RequestParam("pw") String pw,
                        @RequestParam(value = "rememberId", required = false) String rememberId, // ID기억하기 체크박스
                        HttpSession session,
                        HttpServletResponse response,
                        Model model) {

        log.debug("로그인 데이터 : id:{} pw:{} check={}", id, pw, rememberId);

        // 서비스로 로그인 검증 (select 사용)
        MemberDTO dto = MemberDTO.builder()
                .id(id)
                .pw(pw)
                .build();

        try {
            // ID + PW가 맞지 않으면 서비스에서 EntityNotFoundException 던지도록 구현해둠
            MemberDTO loginMember = ms.select(dto);
            log.debug("로그인 성공: {}", loginMember.getId());
        } catch (EntityNotFoundException e) {
            // 로그인 실패 시 로그인 페이지로 다시 이동
            model.addAttribute("msg", e.getMessage()); // ex: "아이디 또는 비밀번호가 일치하지 않습니다."
            model.addAttribute("id", id); // 사용자가 입력한 아이디 유지
            return "member/loginForm";
        }

        // 로그인 성공 세션에 아이디 저장
		session.setAttribute("loginId", id); // home.html에서 ${session.loginId}로 사용 중

		// 체크박스 체크했으면 쿠키에 아이디 저장
		if (rememberId != null) {  // 체크박스가 체크되면 값이 넘어옴
			Cookie cookie = new Cookie("loginId", id);
			cookie.setPath("/");
			cookie.setMaxAge(60 * 60 * 24 * 7);
			response.addCookie(cookie);
		} else {
			// 체크 안 했으면 / 기존 쿠키 지우기
			Cookie cookie = new Cookie("loginId", "");
			cookie.setPath("/");
			cookie.setMaxAge(0);
			response.addCookie(cookie);
		}

        return "redirect:/";
    }

    @GetMapping("logout")
    public String logout(HttpSession session,
                         HttpServletResponse response) {

        // 세션에서 로그인 정보 삭제
        session.removeAttribute("loginId");


        return "redirect:/";
    }

    /* 
     * 3. 회원목록
     */

    @GetMapping("list")
    public String list(Model model) {

        // 서비스에서 회원목록 가져오기
        List<MemberDTO> memberList = ms.selectAll();

        // HTML에서 사용하도록 모델에 담기
        model.addAttribute("memberList", memberList);

        return "member/list";
    }

}
