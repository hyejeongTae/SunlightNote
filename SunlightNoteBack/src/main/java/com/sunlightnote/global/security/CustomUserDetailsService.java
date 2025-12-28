package com.sunlightnote.global.security;

import com.sunlightnote.domain.user.UserDao;
import com.sunlightnote.domain.user.UserDto;
import com.sunlightnote.domain.user.UserModel;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * security 단에서 로그인 진행
 * user 도메인은 로그인 외 기능만 담당(책임 분리)
 */
@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserDao userDao;
    public CustomUserDetailsService(UserDao userDao) {
        this.userDao = userDao;
    }

    /**
     * 로그인 시도시 정보를 조회한 뒤 UserDetails 구현체 반환
     * @param username - email 의
     * @return CustomUserDetails(userDetails 구현체)
     * @throws UsernameNotFoundException
     */
    @Transactional(readOnly = true)
    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        UserModel user = userDao.findByEmail(username);
        if(user == null) {
            throw new UsernameNotFoundException("User not found with email: " + username);
        }

        UserDto result = new UserDto(
                user.getId(),
                user.getEmail(),
                user.getPassword(),
                user.getNickname(),
                user.getGender(),
                user.getBirthdate(),
                user.isStatus(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
        return new CustomUserDetails(result);
    }
}
