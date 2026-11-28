package com.example.wavifybe.service;

import com.cloudinary.Cloudinary;
import com.example.wavifybe.dto.response.SongResponse;
import com.example.wavifybe.entity.Song;
import com.example.wavifybe.entity.User;
import com.example.wavifybe.entity.UserRole;
import com.example.wavifybe.mapper.SongMapper;
import com.example.wavifybe.repository.FavoriteSongRepository;
import com.example.wavifybe.repository.SongRepository;
import com.example.wavifybe.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.*;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class SongServiceTest {

    @Mock
    SongMapper songMapper;
    @Mock
    SongRepository songRepository;
    @Mock
    UserRepository userRepository;
    @Mock
    FavoriteSongRepository favoriteSongRepository;
    @Mock
    Cloudinary cloudinary;

    @InjectMocks
    SongService songService;

    private User uploader;

    @BeforeEach
    void setUp() {
        uploader = new User();
        uploader.setId(UUID.randomUUID());
        uploader.setEmail("artist@example.com");
        uploader.setRole(UserRole.USER);

        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        uploader.getEmail(),
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_USER"))
                )
        );
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getSongsByUploader_returnsPagedSongsSortedByCreatedAtDesc() {
        Song song = new Song();
        song.setId(UUID.randomUUID());
        song.setTitle("Track 1");
        song.setUploader(uploader);

        SongResponse dto = SongResponse.builder().id(song.getId()).title("Track 1").build();
        Pageable expectedPageable = PageRequest.of(0, 20, Sort.by("createdAt").descending());

        when(userRepository.findByEmail(uploader.getEmail())).thenReturn(Optional.of(uploader));
        when(songRepository.findByUploaderId(uploader.getId(), expectedPageable))
                .thenReturn(new PageImpl<>(List.of(song), expectedPageable, 1));
        when(songMapper.toSongResponse(song)).thenReturn(dto);

        Page<SongResponse> result = songService.getSongsByUploader(0, 20);

        assertThat(result.getContent()).containsExactly(dto);
        assertThat(result.getSize()).isEqualTo(20);
        verify(songRepository).findByUploaderId(uploader.getId(), expectedPageable);
    }
}
