package com.springboot.mapper;


import com.springboot.entity.Ticket;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Repository
public class TicketDao {
    private final Map<Long, Ticket> store = new ConcurrentHashMap<>();
    private final AtomicLong idgenerator = new AtomicLong(1);

    public Ticket save(Ticket ticket) {
        if(ticket.getId()==null){
            ticket.setId(idgenerator.getAndIncrement());
        }
        store.put(ticket.getId(),ticket);
        return ticket;
    }
    public List<Ticket> findAll(){
        return new ArrayList<>(store.values());
    }
    public Optional<Ticket> findById(Long id){
        return  Optional.ofNullable(store.get(id));
    }
    public boolean  deleteById(Long id){
        return store.remove(id) != null;
    }
}
