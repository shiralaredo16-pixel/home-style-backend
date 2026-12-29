package com.example.security.repository;

import com.example.security.model.Favorite;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface FavoriteRepository extends JpaRepository<Favorite, Long> {

    List<Favorite> findByUsername(String username);

    Optional<Favorite> findByUsernameAndItem_Id(String username, Long itemId);

    void deleteByUsernameAndItem_Id(String username, Long itemId);
}
