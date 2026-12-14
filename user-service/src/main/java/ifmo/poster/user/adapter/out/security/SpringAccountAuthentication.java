package ifmo.poster.user.adapter.out.security;

import ifmo.poster.user.application.port.out.AccountAuthentication;
import ifmo.poster.user.domain.UserAccount;
import ifmo.poster.user.application.AuthenticationFailedException;
import ifmo.poster.user.adapter.out.security.PosterUserDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.DisabledException;
import org.springframework.security.authentication.LockedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SpringAccountAuthentication implements AccountAuthentication {

    private final AuthenticationManager authenticationManager;
    private final UserDetailsService userDetailsService;

    @Override
    public UserAccount authenticate(String userName, String password) {
        try {
            var authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(userName, password)
            );
            return ((PosterUserDetails) authentication.getPrincipal()).account();
        } catch (DisabledException ex) {
            throw new AuthenticationFailedException("Учётная запись отключена");
        } catch (LockedException ex) {
            throw new AuthenticationFailedException("Учётная запись заблокирована");
        } catch (AuthenticationException ex) {
            throw new AuthenticationFailedException("Неверное имя пользователя или пароль");
        }
    }

    @Override
    public UserAccount loadByUsername(String userName) {
        try {
            return ((PosterUserDetails) userDetailsService.loadUserByUsername(userName)).account();
        } catch (UsernameNotFoundException ex) {
            throw new AuthenticationFailedException("Недействительный или просроченный refresh-токен");
        }
    }
}
