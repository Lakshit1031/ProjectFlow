package com.hcl.people_service.service.impl;

import com.hcl.people_service.dto.AccountAvatarRequest;
import com.hcl.people_service.dto.AccountAvatarResponse;
import com.hcl.people_service.model.AccountAvatar;
import com.hcl.people_service.model.User;
import com.hcl.people_service.repository.AccountAvatarRepository;
import com.hcl.people_service.repository.UserRepository;
import com.hcl.people_service.service.AccountAvatarService;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import javax.imageio.ImageIO;
import javax.imageio.ImageReader;
import javax.imageio.stream.MemoryCacheImageInputStream;

import java.awt.Graphics2D;
import java.awt.image.BufferedImage;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;

import java.util.Base64;

@Service
public class AccountAvatarServiceImpl
        implements AccountAvatarService {

    private static final int MAX_BYTES = 128 * 1024;

    private static final int IMAGE_SIZE = 256;

    private final AccountAvatarRepository avatars;
    private final UserRepository users;

    public AccountAvatarServiceImpl(
            AccountAvatarRepository avatars,
            UserRepository users) {

        this.avatars = avatars;
        this.users = users;
    }

    @Override
    @Transactional(readOnly = true)
    public AccountAvatarResponse getAvatar(Long userId) {

        activeUser(userId, false);

        return avatars.findById(userId)
                .map(avatar -> response(
                        avatar.getImageData()
                ))
                .orElseGet(() ->
                        new AccountAvatarResponse(null)
                );
    }

    @Override
    @Transactional
    public AccountAvatarResponse updateAvatar(
            Long userId,
            AccountAvatarRequest request) {

        byte[] image = validateImage(request.image());

        User user = activeUser(userId, true);

        AccountAvatar avatar = avatars.findById(userId)
                .orElseGet(() ->
                        new AccountAvatar(user, image)
                );

        avatar.setImageData(image);

        AccountAvatar saved = avatars.saveAndFlush(avatar);

        return response(saved.getImageData());
    }

    @Override
    @Transactional
    public void removeAvatar(Long userId) {

        activeUser(userId, true);

        avatars.findById(userId)
                .ifPresent(avatars::delete);
    }

    private User activeUser(Long userId, boolean lock) {

        return (
                lock
                        ? users.findByIdForUpdate(userId)
                        : users.findById(userId)
        )
                .filter(User::isEnabled)
                .orElseThrow(() ->
                        new ResponseStatusException(
                                HttpStatus.UNAUTHORIZED,
                                "Account unavailable"
                        )
                );
    }

    private byte[] validateImage(String base64) {

        byte[] bytes;

        try {

            bytes = Base64.getDecoder().decode(base64);

        } catch (IllegalArgumentException ex) {

            throw bad("Invalid image encoding");
        }

        if (bytes.length == 0 || bytes.length > MAX_BYTES) {

            throw bad(
                    "Profile picture must not exceed 128 KB"
            );
        }

        try (
                var stream =
                        new MemoryCacheImageInputStream(
                                new ByteArrayInputStream(bytes)
                        );

                var output = new ByteArrayOutputStream()
        ) {

            var readers = ImageIO.getImageReaders(stream);

            if (!readers.hasNext()) {

                throw bad("Unsupported image format");
            }

            ImageReader reader = readers.next();

            try {

                if (!"JPEG".equalsIgnoreCase(
                        reader.getFormatName())) {

                    throw bad(
                            "Profile picture must be a JPEG image"
                    );
                }

                reader.setInput(stream, true, true);

                int width = reader.getWidth(0);

                int height = reader.getHeight(0);

                if (width != IMAGE_SIZE
                        || height != IMAGE_SIZE) {

                    throw bad(
                            "Profile picture must be 256 x 256 pixels"
                    );
                }

                BufferedImage original = reader.read(0);

                BufferedImage clean = new BufferedImage(
                        IMAGE_SIZE,
                        IMAGE_SIZE,
                        BufferedImage.TYPE_INT_RGB
                );

                Graphics2D graphics = clean.createGraphics();

                try {

                    graphics.drawImage(
                            original,
                            0,
                            0,
                            null
                    );

                } finally {

                    graphics.dispose();
                }

                if (!ImageIO.write(clean, "jpeg", output)) {

                    throw bad("Could not process image");
                }

                byte[] sanitized = output.toByteArray();

                if (sanitized.length > MAX_BYTES) {

                    throw bad("Processed image is too large");
                }

                return sanitized;

            } finally {

                reader.dispose();
            }

        } catch (IOException ex) {

            throw bad("Invalid or damaged profile picture");
        }
    }

    private AccountAvatarResponse response(byte[] image) {

        return new AccountAvatarResponse(
                "data:image/jpeg;base64,"
                        + Base64.getEncoder()
                        .encodeToString(image)
        );
    }

    private ResponseStatusException bad(String message) {

        return new ResponseStatusException(
                HttpStatus.BAD_REQUEST,
                message
        );
    }
}