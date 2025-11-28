package net.datasa.ex1_db.Repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import net.datasa.ex1_db.domain.dto.MemberDTO;
import net.datasa.ex1_db.domain.entity.MemberEntity;

@Repository
public interface MemberRepositoy extends JpaRepository<MemberEntity, String> {
    
}
