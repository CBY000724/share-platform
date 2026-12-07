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
    // 조회/전송 공통 메서드

    // 대여 건 조회 + 로그인 회원이 이 대여의 소유자 또는 대여자인지 확인 (제3자는 403 차단)
    private RentalEntity getRentalAndCheckParticipant(Long rentalId, String username) {
        // 대여, 대여자, 물품, 소유자를 SQL 1번으로 같이 조회 (폴링 시 콘솔 SQL 출력 최소화)
        RentalEntity rentalEntity = rentalRepository.findByIdWithParticipants(rentalId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "대여 신청을 찾을 수 없습니다."));

        String borrowerUsername = rentalEntity.getMember().getUsername();
        String lenderUsername = rentalEntity.getItem().getMember().getUsername();

        // 대여자도, 소유자도 아니면 접근 불가
        if (!borrowerUsername.equals(username) && !lenderUsername.equals(username)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "해당 대여의 소유자 또는 대여자만 채팅할 수 있습니다.");
        }

        return rentalEntity;
    }

    // 채팅방 자체가 열리는 상태인지 확인 (승인 이후 상태만 가능, 대기/대여불가는 불가)
    private boolean isChatOpened(String status) {
        return "승인".equals(status) || "대여중".equals(status) || "반납".equals(status) || "취소".equals(status);
    }

    // 새 메시지를 보낼 수 있는 상태인지 확인 (승인, 대여중만 가능 / 반납, 취소는 읽기 전용)
    private boolean isChatWritable(String status) {
        return "승인".equals(status) || "대여중".equals(status);
    }

    // 메시지 Entity 1개 -> 화면용 응답 DTO 1개로 변환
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

    // 1. 채팅 메시지 전체 조회 (GET /api/rental/{rentalId}/chat/messages)
    @Transactional(readOnly = true)
    public RentalChatRoomResponseDto getMessages(Long rentalId, String username) {

        // 1) 대여 건 조회 + 소유자/대여자 권한 검사
        RentalEntity rentalEntity = getRentalAndCheckParticipant(rentalId, username);

        // 2) 아직 승인된 적 없는 상태("대기", "대여불가")면 차단
        String status = rentalEntity.getRentalStatus();
        if (!isChatOpened(status)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "승인된 대여 건만 채팅을 이용할 수 있습니다.");
        }

        // 3) 이 대여 건의 채팅 메시지 전체를 오래된 순으로 조회
        List<RentalChatMessageEntity> entityList = chatMessageRepository.findByRentalIdWithSender(rentalId);

        // 4) Entity 목록 -> 화면(JSON)용 DTO 목록으로 변환
        String lenderUsername = rentalEntity.getItem().getMember().getUsername();
        List<RentalChatMessageResponseDto> messageDtos = new ArrayList<>();
        for (RentalChatMessageEntity entity : entityList) {
            messageDtos.add(toMessageDto(entity, username, lenderUsername));
        }

        // 5) 대화 상대방 이름·역할 계산 (내가 소유자면 상대는 대여자, 내가 대여자면 상대는 소유자)
        boolean isLender = lenderUsername.equals(username);
        String counterpartName = isLender
                ? rentalEntity.getMember().getName()
                : rentalEntity.getItem().getMember().getName();
        String counterpartRole = isLender ? "대여자" : "물품 소유자";

        // 6) 현재 전송 가능 여부("승인", "대여중")와 메시지 목록을 묶어서 반환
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
    public RentalChatMessageResponseDto sendMessage(Long rentalId, String username, String content) {

        // 1) 대여 건 조회 + 소유자/대여자 권한 검사
        RentalEntity rentalEntity = getRentalAndCheckParticipant(rentalId, username);

        // 2) 대여 상태 검사: "승인", "대여중"만 전송 허용 (반납·취소·대기는 409)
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

        // 3) 메시지 내용 검사 (null 방지 + 앞뒤 공백 제거 + 빈 값/1000자 초과 차단)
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

        // 4) 보낸 회원 조회
        MemberEntity sender = memberRepository.findByUsername(username)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "회원 정보를 찾을 수 없습니다."));

        // 5) Entity 생성 후 DB 저장
        RentalChatMessageEntity message = new RentalChatMessageEntity(rentalEntity, sender, content);
        RentalChatMessageEntity saved = chatMessageRepository.save(message);

        // 6) 저장된 메시지 1개를 응답 DTO로 변환해서 반환
        String lenderUsername = rentalEntity.getItem().getMember().getUsername();
        return toMessageDto(saved, username, lenderUsername);
    }
}
