package com.example.wavifybe.service;

import com.example.wavifybe.dto.response.PlaylistSongResponse;
import com.example.wavifybe.dto.response.SongResponse;
import com.example.wavifybe.entity.*;
import com.example.wavifybe.mapper.PlaylistMapper;
import com.example.wavifybe.repository.PlaylistRepository;
import com.example.wavifybe.repository.PlaylistSongRepository;
import com.example.wavifybe.repository.SongRepository;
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
class PlaylistSongServiceTest {

    @Mock
    PlaylistRepository playlistRepository;
    @Mock
    PlaylistSongRepository playlistSongRepository;
    @Mock
    SongRepository songRepository;
    @Mock
    PlaylistMapper playlistMapper;

    @InjectMocks
    PlaylistSongService playlistSongService;

    private UUID playlistId;
    private Playlist publicPlaylist;

    @BeforeEach
    void setUp() {
        User owner = new User();
        owner.setId(UUID.randomUUID());
        owner.setEmail("owner@example.com");

        playlistId = UUID.randomUUID();
        publicPlaylist = new Playlist();
        publicPlaylist.setId(playlistId);
        publicPlaylist.setOwner(owner);
        publicPlaylist.setVisibility(Visibility.PUBLIC);
    }

    @AfterEach
    void tearDown() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void getPlaylistSongs_anonymousCaller_queriesWithNullViewerEmailAndPageable() {
        PlaylistSong ps = new PlaylistSong();
        ps.setPosition(1);
        PlaylistSongResponse dto = PlaylistSongResponse.builder()
                .song(SongResponse.builder().id(UUID.randomUUID()).build())
                .position(1)
                .build();
        Pageable expectedPageable = PageRequest.of(0, 20, Sort.by("position").ascending());

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(publicPlaylist));
        when(playlistSongRepository.findVisibleByPlaylistId(playlistId, null, false, expectedPageable))
                .thenReturn(new PageImpl<>(List.of(ps), expectedPageable, 1));
        when(playlistMapper.toPlaylistSongResponse(ps)).thenReturn(dto);

        Page<PlaylistSongResponse> result = playlistSongService.getPlaylistSongs(playlistId, 0, 20);

        assertThat(result.getContent()).containsExactly(dto);
        verify(playlistSongRepository).findVisibleByPlaylistId(playlistId, null, false, expectedPageable);
    }

    @Test
    void getPlaylistSongs_adminCaller_passesViewerEmailAndAdminTrue() {
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        "admin@example.com",
                        "password",
                        List.of(new SimpleGrantedAuthority("ROLE_ADMIN"))
                )
        );

        PlaylistSong ps = new PlaylistSong();
        ps.setPosition(1);
        PlaylistSongResponse dto = PlaylistSongResponse.builder().position(1).build();
        Pageable expectedPageable = PageRequest.of(1, 20, Sort.by("position").ascending());

        when(playlistRepository.findById(playlistId)).thenReturn(Optional.of(publicPlaylist));
        when(playlistSongRepository.findVisibleByPlaylistId(playlistId, "admin@example.com", true, expectedPageable))
                .thenReturn(new PageImpl<>(List.of(ps), expectedPageable, 21));
        when(playlistMapper.toPlaylistSongResponse(ps)).thenReturn(dto);

        Page<PlaylistSongResponse> result = playlistSongService.getPlaylistSongs(playlistId, 1, 20);

        assertThat(result.getContent()).containsExactly(dto);
        verify(playlistSongRepository).findVisibleByPlaylistId(playlistId, "admin@example.com", true, expectedPageable);
    }
}
