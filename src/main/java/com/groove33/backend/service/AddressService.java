package com.groove33.backend.service;

import com.groove33.backend.dto.request.AddressRequest;
import com.groove33.backend.dto.response.AddressResponse;
import com.groove33.backend.entity.Address;
import com.groove33.backend.entity.Comuna;
import com.groove33.backend.entity.Region;
import com.groove33.backend.entity.User;
import com.groove33.backend.exception.ApiException;
import com.groove33.backend.mapper.LocationMapper;
import com.groove33.backend.repository.AddressRepository;
import com.groove33.backend.repository.ComunaRepository;
import com.groove33.backend.repository.RegionRepository;
import com.groove33.backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AddressService {

    private final AddressRepository addressRepository;
    private final RegionRepository regionRepository;
    private final ComunaRepository comunaRepository;
    private final UserRepository userRepository;
    private final LocationMapper locationMapper;

    @Transactional(readOnly = true)
    public List<AddressResponse> list(Long userId) {
        return addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId)
                .stream().map(locationMapper::toResponse).toList();
    }

    @Transactional
    public AddressResponse create(Long userId, AddressRequest request) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> ApiException.notFound("Usuario no encontrado."));
        Region region = regionRepository.findById(request.regionId())
                .orElseThrow(() -> ApiException.badRequest("invalid_region", "Región inválida."));
        Comuna comuna = comunaRepository.findById(request.comunaId())
                .orElseThrow(() -> ApiException.badRequest("invalid_comuna", "Comuna inválida."));
        if (!comuna.getRegion().getId().equals(region.getId())) {
            throw ApiException.badRequest("invalid_comuna", "La comuna no pertenece a la región.");
        }
        boolean makeDefault = request.isDefault() || addressRepository.findByUserIdOrderByIsDefaultDescCreatedAtDesc(userId).isEmpty();
        if (makeDefault) addressRepository.clearDefault(userId);
        Address address = Address.builder()
                .user(user)
                .label(request.label())
                .recipient(request.recipient())
                .phone(request.phone())
                .street(request.street().trim())
                .region(region)
                .comuna(comuna)
                .isDefault(makeDefault)
                .build();
        return locationMapper.toResponse(addressRepository.save(address));
    }

    @Transactional
    public AddressResponse update(Long userId, Long id, AddressRequest request) {
        Address address = owned(userId, id);
        Region region = regionRepository.findById(request.regionId())
                .orElseThrow(() -> ApiException.badRequest("invalid_region", "Región inválida."));
        Comuna comuna = comunaRepository.findById(request.comunaId())
                .orElseThrow(() -> ApiException.badRequest("invalid_comuna", "Comuna inválida."));
        if (!comuna.getRegion().getId().equals(region.getId())) {
            throw ApiException.badRequest("invalid_comuna", "La comuna no pertenece a la región.");
        }
        if (request.isDefault()) addressRepository.clearDefault(userId);
        address.setLabel(request.label());
        address.setRecipient(request.recipient());
        address.setPhone(request.phone());
        address.setStreet(request.street().trim());
        address.setRegion(region);
        address.setComuna(comuna);
        address.setDefault(request.isDefault());
        return locationMapper.toResponse(addressRepository.save(address));
    }

    @Transactional
    public void delete(Long userId, Long id) {
        Address address = owned(userId, id);
        addressRepository.delete(address);
    }

    private Address owned(Long userId, Long id) {
        Address address = addressRepository.findById(id)
                .orElseThrow(() -> ApiException.notFound("Dirección no encontrada."));
        if (!address.getUser().getId().equals(userId)) {
            throw ApiException.forbidden("No puedes modificar esta dirección.");
        }
        return address;
    }
}
