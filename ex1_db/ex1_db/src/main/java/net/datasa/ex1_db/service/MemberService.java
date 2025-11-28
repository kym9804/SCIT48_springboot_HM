package net.datasa.ex1_db.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import net.datasa.ex1_db.Repository.MemberRepositoy;
import net.datasa.ex1_db.domain.dto.MemberDTO;
import net.datasa.ex1_db.domain.entity.MemberEntity;

@Slf4j
@Service
@Transactional
@RequiredArgsConstructor
public class MemberService {

    // 회원목록(DB)
    private final MemberRepositoy mbr;

    // DTO -> Entity 변환
    private MemberEntity toEntity(MemberDTO dto) {
        MemberEntity entity = new MemberEntity();
        entity.setId(dto.getId());
        entity.setPw(dto.getPw());
        entity.setName(dto.getName());
        entity.setPhone(dto.getPhone());
        return entity;
    }

    // Entity -> DTO 변환
    private MemberDTO toDTO(MemberEntity entity) {
        return MemberDTO.builder()
                .id(entity.getId())
                .pw(entity.getPw())
                .name(entity.getName())
                .phone(entity.getPhone())
                .build();
    }

    /**
     * 회원가입
     * - 이미 같은 ID가 있으면 false 리턴
     * - 없으면 저장 후 true 리턴
     */
    public boolean save(MemberDTO dto) {
        if (mbr.existsById(dto.getId())) {
            log.warn("이미 존재하는 아이디입니다. id={}", dto.getId());
            return false;
        }

        MemberEntity entity = toEntity(dto);
        mbr.save(entity);
        log.debug("회원 가입 완료: {}", entity.getId());
        return true;
    }

    /**
     * 회원확인 (로그인)
     * - ID로 회원 조회 후 PW 일치 여부 체크
     * - 일치하면 해당 회원정보 DTO 반환
     * - 실패하면 EntityNotFoundException 발생 (또는 null 리턴으로 바꿔도 됨)
     */
    public MemberDTO select(MemberDTO dto) {

        MemberEntity entity = mbr.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("존재하지 않는 아이디입니다."));

        if (!entity.getPw().equals(dto.getPw())) {
            throw new EntityNotFoundException("비밀번호가 일치하지 않습니다.");
        }

        return toDTO(entity);
    }

    /**
     * 회원 삭제
     */
    public void delete(String id) {
        if (!mbr.existsById(id)) {
            throw new EntityNotFoundException("삭제할 회원이 존재하지 않습니다. id=" + id);
        }
        mbr.deleteById(id);
        log.debug("회원 삭제 완료: {}", id);
    }

    /**
     * 회원목록 전체 조회
     */
    public List<MemberDTO> selectAll() {

        return mbr.findAll()
                  .stream()
                  .map(this::toDTO)
                  .collect(Collectors.toList());
    }

    /**
     * 회원정보 수정
     * - id로 회원을 찾은 뒤, pw/name/phone 변경
     */
    public void update(MemberDTO dto) {

        MemberEntity entity = mbr.findById(dto.getId())
                .orElseThrow(() -> new EntityNotFoundException("수정할 회원이 존재하지 않습니다. id=" + dto.getId()));

        entity.setPw(dto.getPw());
        entity.setName(dto.getName());
        entity.setPhone(dto.getPhone());

        mbr.save(entity);

        log.debug("회원 정보 수정 완료: {}", dto.getId());
    }
}
