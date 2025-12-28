package com.sunlightnote.domain.user;

import com.sunlightnote.global.jwt.JwtUtil;
import com.sunlightnote.global.security.CustomUserDetails;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;

@Service
public class UserServiceImpl implements UserService {

    private final UserDao userDao;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private JwtUtil jwtUtil;

    public UserServiceImpl(UserDao userDao, PasswordEncoder passwordEncoder,
            AuthenticationManager authenticationManager, JwtUtil jwtUtil) {
        this.userDao = userDao;
        this.passwordEncoder = passwordEncoder;
        this.authenticationManager = authenticationManager;
        this.jwtUtil = jwtUtil;
    }

    // 회원가입
    @Override
    public UserDto registUser(UserDto user) {
        // 필수 입력 항목 입력 여부 확인
        if (user.getEmail() == null || user.getPassword() == null || user.getNickname() == null) {
            throw new IllegalArgumentException("이메일과 비밀번호는 필수입니다.");
        }

        // 이메일 중복 확인
        checkEmail(user.getEmail());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        userDao.insertUser(user);
        return user;
    }

    // 이메일 중복 확인
    @Override
    public void checkEmail(String email) {
        int result = userDao.emailDoubleCheck(email);
        if (result > 0) {
            throw new RuntimeException("이미 사용중인 이메일입니다.");
        }
    }

    // 내 정보 조회
    @Override
    public UserDto getProfile(Long id) {
        if (id == null) {
            throw new RuntimeException("유효하지 않은 사용자 ID입니다.");
        } // 예외처리 어떻게 할지 고민
        UserModel user = userDao.selectUserById(id);
        return new UserDto(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                user.getNickname(),
                user.getGender(),
                user.getBirthdate(),
                user.isStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt());
    }

    // 로그인 - JWT 토큰 발급
    @Override
    public UserLoginResponseDto login(String email, String password) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(email, password));

            CustomUserDetails principal = (CustomUserDetails) auth.getPrincipal();
            UserDto user = principal.getUser();

            Long userId = user.getId();
            String token = jwtUtil.createToken(userId);

            return new UserLoginResponseDto(userId, user.getEmail(), user.getNickname(), token);

        } catch (DisabledException e) {
            // 비활성화 계정 (isEnabled()=false)
            throw new RuntimeException("ACCOUNT_DEACTIVATED");
        } catch (BadCredentialsException e) {
            // 비밀번호 불일치
            throw new RuntimeException("BAD_CREDENTIALS");
        } catch (UsernameNotFoundException e) {
            // 계정 없음 (설정에 따라 BadCredentials로 뭉개질 수도 있음)
            throw new RuntimeException("USER_NOT_FOUND");
        } catch (AuthenticationException e) {
            // 기타 인증 실패
            throw new RuntimeException("AUTH_FAILED");
        }
    }

    // 회원정보 수정
    @Override
    public void updateProfile(Long id, UserDto user) {
        user.setId(id);
        UserModel origin = userDao.selectUserById(id);
        if (origin == null) {
            throw new RuntimeException("유효하지 않은 사용자 ID입니다.");
        }
        user.setEmail(origin.getEmail());
        user.setPassword(origin.getPassword());
        user.setStatus(origin.isStatus());
        user.setCreatedAt(origin.getCreatedAt());
        user.setUpdatedAt(LocalDate.now());
        userDao.updateUser(user);
    }

    // 비밀번호 변경
    @Override
    public void updatePassword(Long id, String oldPassword, String newPassword) {
        UserModel user = userDao.selectUserById(id);
        if (user == null) {
            System.out.println("wow");
        }
        System.out.println(user.getId());
        System.out.println(user.getPassword());

        if (user == null) {
            throw new RuntimeException("유효하지 않은 사용자 ID입니다.");
        }
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new RuntimeException("기존 비밀번호가 일치하지 않습니다.");
        }
        String encodedNewPassword = passwordEncoder.encode(newPassword);
        userDao.updatePassword(id, user.getPassword(), encodedNewPassword);
    }

    // 회원 비활성화
    @Override
    public void deactivateUser(Long id, String password) {
        UserModel user = userDao.selectUserById(id);
        if (user == null) {
            throw new RuntimeException("유효하지 않은 사용자 ID입니다.");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("비밀번호가 일치하지 않습니다.");
        }
        userDao.deactivateProfile(user);
    }

    // 회원 활성화
    @Override
    public void activateUser(String email, String password) {
        UserModel user = userDao.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("USER_NOT_FOUND");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("BAD_CREDENTIALS");
        }
        user.setStatus(true);
        userDao.activateProfile(user);
    }

    @Override
    @Transactional
    public Long upsertKakaoUser(Long kakaoId, String nickname) {
        UserModel user = userDao.selectByKakaoId(kakaoId);
        if (user != null)
            return user.getId();

        UserModel newUser = new UserModel();
        newUser.setKakaoId(kakaoId);
        newUser.setNickname(nickname);
        userDao.insertKakaoUser(newUser);

        return newUser.getId();
    }

}
