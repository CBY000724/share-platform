package com.example.project.rental.service;

import com.example.project.member.entity.MemberEntity;
import com.example.project.member.repository.MemberRepository;
import com.example.project.rental.dto.RentalChatMessageResponseDto;
import com.example.project.rental.dto.RentalChatRoomResponseDto;
import com.example.project.rental.entity.RentalChatMessageEntity;
import com.example.project.rental.entity.RentalEntity;
import com.example.project.rental.repository.RentalChatMessageRepository;
import com.example.project.rental.repository.RentalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class RentalChatService {
    /*
     * RentalChatMessageRequestDto >> 요청: 메세지 전송용
     * RentalChatMessageResponseDto >> 응답: 말풍선 1개
     * RentalChatRoomResponseDto >> 응답: 채팅방 상태 + 말풍선 목록
     */

    // 대여 정보 조회용 (소유자·대여자가 누구인지, 현재 상태가 승인/대여중/반납인지 확인)
    private final RentalRepository rentalRepository;
    // 메시지 보낸 회원 정보 조회용
    private final MemberRepository memberRepository;
    // 채팅 메시지 저장·조회용
    private final RentalChatMessageRepository chatMessageRepository;

    // ============================================
    // getMessage/sendMessage 에서 사용하는 공통 메서드

    // 대여 건 조회 + 이 대여의 소유자 또는 대여자 본인인지 권한 확인 (제3자는 403 차단)
    private RentalEntity getRentalAndCheckParticipant(Long rentalId, String username) {
        RentalEntity rentalEntity = rentalRepository.findById(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND,"대여 신청을 찾을 수 없습니다."));

        String borrowerUsername = rentalEntity.getMember().getUsername();
        String lenderUsername = rentalEntity.getItem().getMember().getUsername();

        // 이 대여신청의 대여자도, 소유자도 아니면 접근 불가(403)
        if (!borrowerUsername.equals(username) && !lenderUsername.equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "해당 대여의 소유자 또는 대여자만 채팅할 수 있습니다.");
        }

        return rentalEntity;
    }

    // 채팅방 자체가 열리는 상태인지 확인 (승인 이후 상태만 조회 가능, 대기/대여불가는 불가)
    private boolean isChatOpened(String status) {
        return "승인".equals(status) || "대여중".equals(status) || "반납".equals(status) || "취소".equals(status);
    }

    // 새 메시지를 보낼 수 있는 상태인지 확인 (승인, 대여중만 가능 / 반납, 취소는 전송 불가)
    private boolean isChatWritable(String status) {
        return "승인".equals(status) || "대여중".equals(status);
    }

    // 메시지 Entity 1개 -> 응답 DTO 1개로 변환하는 도우미 메서드
    private RentalChatMessageResponseDto toMessageDto(
            RentalChatMessageEntity entity,
            String loginUsername,
            String lenderUsername) {

        String senderUsername = entity.getSender().getUsername();
        String senderName = entity.getSender().getName();
        String senderRole = senderUsername.equals(lenderUsername) ? "물품 소유자" : "대여자";
        boolean mine = senderUsername.equals(loginUsername);

        return new RentalChatMessageResponseDto(
                entity.getId(),
                senderName,
                senderRole,
                mine,
                entity.getContent(),
                entity.getMessageCreatedAt()
        );
    }

    // ============================================

    // 1. 채팅 메시지 조회 (GET /api/rental/{rentalId}/chat/messages)
    @Transactional(readOnly = true)
    public RentalChatRoomResponseDto getMessage(Long rentalId, String username, Long afterId) {

        // 1) 대여 건을 찾고, 로그인한 사람이 이 대여의 소유자 또는 대여자인지 검사
        RentalEntity rentalEntity = getRentalAndCheckParticipant(rentalId, username);

        // 2) 아직 승인된 적 없는 상태("대기", "대여불가")면 채팅방 접근 차단
        String status = rentalEntity.getRentalStatus();
        if (!isChatOpened(status)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "승인된 대여 건만 채팅을 이용할 수 있습니다.");
        }

        // 3) 메시지 목록 조회
        //    - afterId가 null이면(처음 열 때): 지금까지의 전체 메시지 조회
        //    - afterId가 있으면(1초 폴링 때): 그 번호 이후에 새로 온 메시지만 조회
        List<RentalChatMessageEntity> entityList;
        if (afterId == null) {
            entityList = chatMessageRepository.findByRentalIdWithSender(rentalId);
        } else {
            entityList = chatMessageRepository.findByRentalIdAfterIdWithSender(rentalId, afterId);
        }

        // 4) DB에서 꺼낸 Entity 목록을 화면(JSON)용 DTO 목록으로 하나씩 변환 (Entity -> DTO)
        String lenderUsername = rentalEntity.getItem().getMember().getUsername();
        List<RentalChatMessageResponseDto> messageDtos = new ArrayList<>();
        for (RentalChatMessageEntity entity : entityList) {
            messageDtos.add(toMessageDto(entity, username, lenderUsername));
        }

        // 5) 대화 상대방 이름·역할 결정
        //    - 지금 로그인한 사람이 소유자라면 상대방은 대여자 / 대여자라면 상대방은 소유자
        boolean isLender = lenderUsername.equals(username);
        String counterpartName = isLender
                ? rentalEntity.getMember().getName()
                : rentalEntity.getItem().getMember().getName();
        String counterpartRole = isLender ? "대여자" : "물품 소유자";

        // 6) 지금 전송 가능한 상태("승인" 또는 "대여중")인지 계산해서 채팅방 상자 DTO로 묶어 반환
        boolean canSend = isChatWritable(status);
        return new RentalChatRoomResponseDto(
                rentalEntity.getId(),
                status,
                canSend,
                counterpartName,
                counterpartRole,
                messageDtos
        );
    }

    // 2. 채팅 메시지 전송/저장 (POST /api/rental/{rentalId}/chat/messages)
    @Transactional
    public RentalChatMessageResponseDto sendMessage(Long rentalId,String username, String content) {

        // 1) 대여 건을 찾고, 로그인한 사람이 소유자 또는 대여자인지 검사
        RentalEntity rentalEntity = getRentalAndCheckParticipant(rentalId, username);

        // 2) 대여 상태 검사: "승인", "대여중"일 때만 전송 허용! (반납·취소·대기 등은 409 오류)
        String status = rentalEntity.getRentalStatus();
        if (!isChatWritable(status)) {
            if ("반납".equals(status)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "반납이 완료되어 채팅을 보낼 수 없습니다.");
            }
            if ("취소".equals(status)) {
                throw new ResponseStatusException(HttpStatus.CONFLICT, "취소된 대여 건은 채팅을 보낼 수 없습니다.");
            }
            throw new ResponseStatusException(HttpStatus.CONFLICT, "승인된 대여 건에서만 채팅을 보낼 수 있습니다.");
        }

        // 3) 메시지 본문 검사: null이면 빈 문자열로 바꾸고, 앞뒤 공백 제거(trim)
        if (content == null) {
            content = "";
        } else {
            content = content.trim();
        }
        if (content.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "메시지 내용을 입력해 주세요.");
        }
        if (content.length() > RentalChatMessageEntity.MAX_CONTENT_LENGTH) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "메시지는 1000자 이내로 입력해 주세요.");
        }

        // 4) 보낸 사람 회원 조회
        MemberEntity sender = memberRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "회원 정보를 찾을 수 없습니다."));

        // 5) Entity 생성(DTO -> Entity) 후 DB에 저장
        RentalChatMessageEntity message = new RentalChatMessageEntity(rentalEntity, sender, content);
        RentalChatMessageEntity saved = chatMessageRepository.save(message);

        // 6) 방금 저장된 말풍선 1개를 응답 DTO로 변환해 반환
        String lenderUsername = rentalEntity.getItem().getMember().getUsername();
        return toMessageDto(saved, username, lenderUsername);
    }
}
