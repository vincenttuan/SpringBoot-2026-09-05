package com.example.demo.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.example.demo.model.Order;

public interface OrderRepository extends JpaRepository<Order, Integer> {
	
	@Query("""
			select o from Order o
			left join fetch o.items item
			left join fetch item.product
			where o.user.username = :username
			""")
	List<Order> findAllByUsernameWithItems(@Param("username") String username);
	
}
