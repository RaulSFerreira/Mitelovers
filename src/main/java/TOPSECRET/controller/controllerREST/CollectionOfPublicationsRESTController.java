package TOPSECRET.controller.controllerREST;

import TOPSECRET.controller.controllerREST.root.linkProvider.CollectionOfPublicationsLinkProvider;
import TOPSECRET.domain.CollectionOfPublications.CollectionOfPublications;
import TOPSECRET.domain.ValueObjects.CollectionOfPublicationsId;
import TOPSECRET.domain.ValueObjects.GenreId;
import TOPSECRET.domain.ValueObjects.UserId;
import TOPSECRET.dto.collectionOfPublications.CollectionOfPublicationsMapper;
import TOPSECRET.dto.collectionOfPublications.request.RequestCollectionOfPublicationsDTO;
import TOPSECRET.dto.collectionOfPublications.response.PublicCollectionOfPublicationsDTO;
import TOPSECRET.dto.collectionOfPublications.response.ResponseCollectionOfPublicationsDTO;
import TOPSECRET.services.CollectionOfPublicationsService;
import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;
import org.springframework.hateoas.Link;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashSet;
import java.util.Set;

import org.springframework.security.core.userdetails.UsernameNotFoundException;

import org.springframework.security.access.AccessDeniedException;

import javax.management.InstanceNotFoundException;
import java.time.LocalDate;
import java.util.List;

import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.linkTo;
import static org.springframework.hateoas.server.mvc.WebMvcLinkBuilder.methodOn;

/**
 * REST controller for managing collections of publications.
 *
 * <p>Exposes HTTP endpoints for collection of publications-related operations,
 * delegating business logic to {@link CollectionOfPublicationsService} and
 * dynamically generating HATEOAS links via {@link CollectionOfPublicationsLinkProvider}.</p>
 */
@RestController
@Tag(name = "Collection Of Publications", description = "Collection Of Publications management endpoints")
@RequestMapping(path = "/collection-of-publications")
public class CollectionOfPublicationsRESTController {

    private final CollectionOfPublicationsService collectionService;
    private final CollectionOfPublicationsLinkProvider linkProvider;

    /**
     * Constructs a new {@code CollectionOfPublicationsRESTController} with the required dependencies.
     *
     * @param service      the service handling collection of publications business logic;
     *                     must not be {@code null}
     * @param linkProvider the provider responsible for generating HATEOAS links;
     *                     must not be {@code null}
     */
    @Autowired
    public CollectionOfPublicationsRESTController(
            CollectionOfPublicationsService service, CollectionOfPublicationsLinkProvider linkProvider) {

        this.collectionService = service;
        this.linkProvider = linkProvider;
    }

    /**
     * Creates a new collection of publications for the specified owner.
     *
     * <p>This endpoint receives the collection data, validates the request,
     * converts the incoming DTO values into their corresponding domain value
     * objects, and delegates the creation and persistence of the collection
     * to the application service.</p>
     *
     * <p>Upon successful creation, a {@link ResponseCollectionOfPublicationsDTO}
     * is returned enriched with HATEOAS links, including a self link to the
     * newly created collection and additional collection-related links.</p>
     *
     * @param requestCollectionDTO the request payload containing the collection
     *                             name and genre identifier; must be valid
     * @param ownerId              the identifier of the user who owns the collection
     * @return a {@link ResponseEntity} containing the created
     * {@link ResponseCollectionOfPublicationsDTO} and HTTP status:
     * <ul>
     *     <li>{@code 201 CREATED} if the collection is successfully created</li>
     *     <li>{@code 400 BAD REQUEST} if the provided data is invalid</li>
     *     <li>{@code 403 FORBIDDEN} if the user is not authorized to create the collection</li>
     *     <li>{@code 500 INTERNAL SERVER ERROR} if an unexpected error occurs</li>
     * </ul>
     */
    @PostMapping("/")
    public ResponseEntity<ResponseCollectionOfPublicationsDTO> createCollectionOfPublications(
            @RequestBody @Valid RequestCollectionOfPublicationsDTO requestCollectionDTO,
            @RequestParam String ownerId) {

        try {
            GenreId genreId = CollectionOfPublicationsMapper.toGenreId(requestCollectionDTO.genreId());
            UserId userId = CollectionOfPublicationsMapper.toUserId(ownerId);

            CollectionOfPublications collection = collectionService.createAndSave(
                    requestCollectionDTO.collectionName(), genreId, userId);

            ResponseCollectionOfPublicationsDTO responseDTO = CollectionOfPublicationsMapper.toDTO(collection);

            List<Link> links = linkProvider.getOwnerLinks(userId);

            links.add(linkTo(methodOn(CollectionOfPublicationsRESTController.class)
                    .getCollectionById(collection.id().toString()))
                    .withSelfRel());

            links.forEach(responseDTO::add);

            return ResponseEntity.status(HttpStatus.CREATED).body(responseDTO);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns the allowed HTTP methods for the {@code /} endpoint.
     *
     * <p>{@code OPTIONS} is always included. {@code POST} is included only if the
     * requesting user is authorized to create a collection of publications.</p>
     *
     * @param userId the identifier of the requesting user; may be {@code null} for anonymous users
     * @return {@code 200 OK} with the {@code Allow} header reflecting the user's permissions;
     * {@code 404 Not Found} if the user does not exist;
     * {@code 400 Bad Request} if the user identifier is invalid
     */
    @RequestMapping(value = "/", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> optionsRoot(@RequestParam(required = false) String userId) {

        Set<HttpMethod> allowedMethods = new LinkedHashSet<>(Set.of(HttpMethod.OPTIONS));

        try {
            if (userId != null) {
                UserId userIdVO = CollectionOfPublicationsMapper.toUserId(userId);

                if (collectionService.canCreateCollection(userIdVO)) {
                    allowedMethods.add(HttpMethod.POST);
                }
            }

            return ResponseEntity.ok()
                    .allow(allowedMethods.toArray(new HttpMethod[0]))
                    .build();

        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Makes the specified collection of publications permanently public.
     *
     * <p>Delegates the operation to {@link CollectionOfPublicationsService}, then retrieves
     * the updated collection and returns it as a {@link ResponseCollectionOfPublicationsDTO},
     * enriched with HATEOAS links permitted for the requesting user.</p>
     *
     * @param collectionId the identifier of the collection to make public;
     *                     must not be {@code null}
     * @param userId       the identifier of the user requesting the operation;
     *                     must not be {@code null}
     * @return a {@link ResponseEntity} containing the updated {@link ResponseCollectionOfPublicationsDTO}
     * with HTTP status {@code 200 OK} on success,
     * {@code 400 Bad Request} if the input is invalid,
     * {@code 403 Forbidden} if the user lacks permission, or
     * {@code 500 Internal Server Error} if an unexpected error occurs
     */
    @PatchMapping("/{collectionId}/make-public")
    public ResponseEntity<ResponseCollectionOfPublicationsDTO> makeCollectionPublic(
            @PathVariable String collectionId,
            @RequestParam String userId) {

        try {

            CollectionOfPublicationsId collectionIdVO =
                    CollectionOfPublicationsMapper.toCollectionId(collectionId);

            UserId userIdVO =
                    CollectionOfPublicationsMapper.toUserId(userId);

            collectionService.makeCollectionPublic(collectionIdVO, userIdVO);

            CollectionOfPublications collection = collectionService.findById(collectionIdVO, userIdVO);

            ResponseCollectionOfPublicationsDTO result = CollectionOfPublicationsMapper.toDTO(collection);

            List<Link> links = linkProvider.getOwnerLinks(userIdVO);
            links.forEach(result::add);

            result.add(linkTo(methodOn(CollectionOfPublicationsRESTController.class)
                    .makeCollectionPublic(collectionId, userId))
                    .withSelfRel());

            return ResponseEntity.status(HttpStatus.OK).body(result);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns the allowed HTTP methods for the {@code /{collectionId}/make-public} endpoint.
     *
     * <p>{@code OPTIONS} is always included. {@code PATCH} is included only if the
     * requesting user is authorized to share a collection of publications.</p>
     *
     * @param collectionId the identifier of the collection; must not be {@code null}
     * @param userId       the identifier of the requesting user; may be {@code null} for anonymous users
     * @return {@code 200 OK} with the {@code Allow} header reflecting the user's permissions;
     * {@code 404 Not Found} if the user does not exist;
     * {@code 400 Bad Request} if the user identifier is invalid
     */
    @RequestMapping(value = "/{collectionId}/make-public", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> optionsMakePublic(
            @PathVariable String collectionId,
            @RequestParam(required = false) String userId) {

        Set<HttpMethod> allowedMethods = new LinkedHashSet<>(Set.of(HttpMethod.OPTIONS));

        try {
            if (userId != null) {
                UserId userIdVO = CollectionOfPublicationsMapper.toUserId(userId);

                if (collectionService.canShareCollection(userIdVO)) {
                    allowedMethods.add(HttpMethod.PATCH);
                }
            }

            return ResponseEntity.ok()
                    .allow(allowedMethods.toArray(new HttpMethod[0]))
                    .build();

        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Changes the visibility of a specified collection of publications to private.
     *
     * <p>Requires the requesting user to be authorized for this operation (e.g., the owner of the collection).
     * Upon success, the returned DTO is enriched with a self-link and other navigational
     * HATEOAS links based on the user's permissions.</p>
     *
     * @param collectionId the unique identifier of the collection to be made private
     * @param userId       the unique identifier of the user performing the request
     * @return HTTP 200 OK with the updated {@link ResponseCollectionOfPublicationsDTO},
     * HTTP 400 BAD REQUEST if the provided identifiers are invalid,
     * HTTP 403 FORBIDDEN if the user lacks the necessary permissions,
     * or HTTP 500 INTERNAL SERVER ERROR if an unexpected error occurs (e.g., entity not found).
     */
    @PatchMapping("/{collectionId}/make-private")
    public ResponseEntity<ResponseCollectionOfPublicationsDTO> makeCollectionPrivate(
            @PathVariable String collectionId,
            @RequestParam String userId) {

        try {

            CollectionOfPublicationsId collectionIdVO =
                    CollectionOfPublicationsMapper.toCollectionId(collectionId);

            UserId userIdVO =
                    CollectionOfPublicationsMapper.toUserId(userId);

            collectionService.makeCollectionPrivate(collectionIdVO, userIdVO);

            CollectionOfPublications collection = collectionService.findById(collectionIdVO, userIdVO);

            ResponseCollectionOfPublicationsDTO result = CollectionOfPublicationsMapper.toDTO(collection);

            List<Link> links = linkProvider.getOwnerLinks(userIdVO);
            links.forEach(result::add);

            result.add(linkTo(methodOn(CollectionOfPublicationsRESTController.class)
                    .makeCollectionPrivate(collectionId, userId))
                    .withSelfRel());

            return ResponseEntity.status(HttpStatus.OK).body(result);

        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns the allowed HTTP methods for the {@code /{collectionId}/make-private} endpoint.
     *
     * <p>{@code OPTIONS} is always included. {@code PATCH} is included only if the
     * requesting user is authorized to share a collection of publications.</p>
     *
     * @param collectionId the identifier of the collection; must not be {@code null}
     * @param userId       the identifier of the requesting user; may be {@code null} for anonymous users
     * @return {@code 200 OK} with the {@code Allow} header reflecting the user's permissions;
     * {@code 404 Not Found} if the user does not exist;
     * {@code 400 Bad Request} if the user identifier is invalid
     */
    @RequestMapping(value = "/{collectionId}/make-private", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> optionsMakePrivate(
            @PathVariable String collectionId,
            @RequestParam(required = false) String userId) {

        Set<HttpMethod> allowedMethods = new LinkedHashSet<>(Set.of(HttpMethod.OPTIONS));

        try {
            if (userId != null) {
                UserId userIdVO = CollectionOfPublicationsMapper.toUserId(userId);

                if (collectionService.canShareCollection(userIdVO)) {
                    allowedMethods.add(HttpMethod.PATCH);
                }
            }

            return ResponseEntity.ok()
                    .allow(allowedMethods.toArray(new HttpMethod[0]))
                    .build();

        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Makes the specified collection of publications public until the given date.
     *
     * <p>Delegates the operation to {@link CollectionOfPublicationsService}, then retrieves
     * the updated collection and returns it as a {@link ResponseCollectionOfPublicationsDTO},
     * enriched with HATEOAS links permitted for the requesting user.</p>
     *
     * @param collectionId the identifier of the collection to make public;
     *                     must not be {@code null}
     * @param publicUntil  the date and time until which the collection should remain public;
     *                     must not be {@code null} and must be in the future
     * @param userId       the identifier of the user requesting the operation;
     *                     must not be {@code null}
     * @return a {@link ResponseEntity} containing the updated {@link ResponseCollectionOfPublicationsDTO}
     * with HTTP status {@code 200 OK} on success,
     * {@code 400 Bad Request} if the input is invalid,
     * {@code 403 Forbidden} if the user lacks permission, or
     * {@code 500 Internal Server Error} if an unexpected error occurs
     */
    @PatchMapping("/{collectionId}/make-public-until")
    public ResponseEntity<ResponseCollectionOfPublicationsDTO> makeCollectionPublicUntil(
            @PathVariable String collectionId,
            @RequestParam LocalDate publicUntil,
            @RequestParam String userId) {

        try {

            CollectionOfPublicationsId collectionIdVO =
                    CollectionOfPublicationsMapper.toCollectionId(collectionId);

            UserId userIdVO =
                    CollectionOfPublicationsMapper.toUserId(userId);


            collectionService.makeCollectionPublicUntil(collectionIdVO, publicUntil, userIdVO);

            CollectionOfPublications collection = collectionService.findById(collectionIdVO, userIdVO);

            ResponseCollectionOfPublicationsDTO result = CollectionOfPublicationsMapper.toDTO(collection);

            List<Link> links = linkProvider.getOwnerLinks(userIdVO);
            links.forEach(result::add);

            result.add(linkTo(methodOn(CollectionOfPublicationsRESTController.class)
                    .makeCollectionPublicUntil(collectionId, publicUntil, userId))
                    .withSelfRel());

            return ResponseEntity.status(HttpStatus.OK).body(result);


        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns the allowed HTTP methods for the {@code /{collectionId}/make-public-until} endpoint.
     *
     * <p>{@code OPTIONS} is always included. {@code PATCH} is included only if the
     * requesting user is authorized to make a collection public until a specified date.</p>
     *
     * @param collectionId the identifier of the collection; must not be {@code null}
     * @param userId       the identifier of the requesting user; may be {@code null} for anonymous users
     * @return {@code 200 OK} with the {@code Allow} header reflecting the user's permissions;
     * {@code 404 Not Found} if the user does not exist;
     * {@code 400 Bad Request} if the user identifier is invalid
     */
    @RequestMapping(value = "/{collectionId}/make-public-until", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> optionsMakePublicUntil(
            @PathVariable String collectionId,
            @RequestParam(required = false) String userId) {

        Set<HttpMethod> allowedMethods = new LinkedHashSet<>(Set.of(HttpMethod.OPTIONS));

        try {
            if (userId != null) {
                UserId userIdVO = CollectionOfPublicationsMapper.toUserId(userId);

                if (collectionService.canMakeCollectionPublicUntil(userIdVO)) {
                    allowedMethods.add(HttpMethod.PATCH);
                }
            }

            return ResponseEntity.ok()
                    .allow(allowedMethods.toArray(new HttpMethod[0]))
                    .build();

        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves all currently public collections associated with a given genre,
     * enriched with a self-link per collection and public HATEOAS navigational links.
     *
     * @param genreId the identifier of the genre whose public collections are to
     *                be retrieved; must not be {@code null}
     * @return a {@link ResponseEntity} containing a list of
     * {@link PublicCollectionOfPublicationsDTO} and:
     * <ul>
     *     <li>{@code 200 OK} if the operation succeeds</li>
     *     <li>{@code 400 BAD REQUEST} if the provided genre identifier is invalid</li>
     *     <li>{@code 500 INTERNAL SERVER ERROR} if an unexpected error occurs</li>
     * </ul>
     */
    @GetMapping("public/genre/{genreId}")
    public ResponseEntity<List<PublicCollectionOfPublicationsDTO>>
    findPublicCollectionsByGenreId(@PathVariable String genreId) {

        try {

            GenreId genreIdVO =
                    CollectionOfPublicationsMapper.toGenreId(genreId);

            List<CollectionOfPublications> collections =
                    collectionService.findPublicCollectionsByGenreId(genreIdVO);

            List<PublicCollectionOfPublicationsDTO> response =
                    collections.stream()
                            .map(collection -> {
                                String ownerName =
                                        collectionService.getUserName(
                                                collection.getOwnerId());

                                PublicCollectionOfPublicationsDTO dto =
                                        CollectionOfPublicationsMapper.toPublicDTO(
                                                collection,
                                                ownerName);

                                dto.add(linkTo(methodOn(CollectionOfPublicationsRESTController.class)
                                        .getCollectionById(collection.id().toString()))
                                        .withSelfRel());

                                return dto;
                            })
                            .toList();

            List<Link> links = linkProvider.getPublicLinks();
            response.forEach(dto -> links.forEach(dto::add));

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves all collections owned by the specified user.
     *
     * <p>The provided user identifier is converted into a {@link UserId}
     * value object and used to retrieve all collections associated with
     * that user. The resulting domain objects are mapped into
     * {@link ResponseCollectionOfPublicationsDTO} instances enriched with
     * HATEOAS links before being returned.</p>
     *
     * @param userId the identifier of the user whose collections are to be
     *               retrieved; must not be {@code null}
     * @return a {@link ResponseEntity} containing a list of
     * {@link ResponseCollectionOfPublicationsDTO} and:
     * <ul>
     *     <li>{@code 200 OK} if the operation succeeds</li>
     *     <li>{@code 400 BAD REQUEST} if the provided user identifier is invalid</li>
     *     <li>{@code 403 FORBIDDEN} if the user is not authorized</li>
     *     <li>{@code 500 INTERNAL SERVER ERROR} if an unexpected error occurs</li>
     * </ul>
     */
    @GetMapping("/owner")
    public ResponseEntity<List<ResponseCollectionOfPublicationsDTO>>
    findCollectionsByOwnerId(@RequestParam String userId) {

        try {

            UserId userIdVO =
                    CollectionOfPublicationsMapper.toUserId(userId);

            List<CollectionOfPublications> collections =
                    collectionService.findAllByOwnerId(userIdVO, userIdVO);

            List<ResponseCollectionOfPublicationsDTO> response =
                    collections.stream()
                            .map(collection -> {
                                ResponseCollectionOfPublicationsDTO dto =
                                        CollectionOfPublicationsMapper.toDTO(collection);

                                dto.add(linkTo(methodOn(CollectionOfPublicationsRESTController.class)
                                        .getCollectionById(collection.id().toString()))
                                        .withSelfRel());

                                return dto;
                            })
                            .toList();

            List<Link> links = linkProvider.getOwnerLinks(userIdVO);
            response.forEach(dto -> links.forEach(dto::add));

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

        } catch (AccessDeniedException e) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns the allowed HTTP methods for the {@code /owner} endpoint.
     *
     * <p>{@code OPTIONS} is always included. {@code GET} is included only if the
     * requesting user is authorized to access their own collections.</p>
     *
     * @param userId the identifier of the requesting user; may be {@code null} for anonymous users
     * @return {@code 200 OK} with the {@code Allow} header reflecting the user's permissions;
     *         {@code 404 Not Found} if the user does not exist;
     *         {@code 400 Bad Request} if the user identifier is invalid
     */
    @RequestMapping(value = "/owner", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> optionsOwner(@RequestParam(required = false) String userId) {

        Set<HttpMethod> allowedMethods = new LinkedHashSet<>(Set.of(HttpMethod.OPTIONS));

        try {
            if (userId != null) {
                UserId userIdVO = CollectionOfPublicationsMapper.toUserId(userId);

                if (collectionService.canGet(userIdVO, userIdVO)) {
                    allowedMethods.add(HttpMethod.GET);
                }
            }

            return ResponseEntity.ok()
                    .allow(allowedMethods.toArray(new HttpMethod[0]))
                    .build();

        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves a collection of publications by its unique identifier.
     *
     * <p>This endpoint retrieves the requested {@link CollectionOfPublications},
     * converts it into a {@link ResponseCollectionOfPublicationsDTO}, and enriches
     * the response with public HATEOAS links.</p>
     *
     * @param collectionId the identifier of the collection to retrieve;
     *                     must correspond to an existing collection
     * @return a {@link ResponseEntity} containing the
     * {@link ResponseCollectionOfPublicationsDTO} and:
     * <ul>
     *     <li>{@code 200 OK} if the collection is successfully retrieved</li>
     *     <li>{@code 404 NOT FOUND} if no collection exists with the given identifier</li>
     *     <li>{@code 500 INTERNAL SERVER ERROR} if an unexpected error occurs</li>
     * </ul>
     */
    @GetMapping("/{collectionId}")
    public ResponseEntity<ResponseCollectionOfPublicationsDTO> getCollectionById(
            @PathVariable String collectionId) {

        try {
            CollectionOfPublicationsId collectionIdVo = CollectionOfPublicationsMapper.toCollectionId(collectionId);
            CollectionOfPublications collection = collectionService.findPublicById(collectionIdVo);
            ResponseCollectionOfPublicationsDTO responseDTO = CollectionOfPublicationsMapper.toDTO(collection);

            List<Link> links = linkProvider.getPublicLinks();

            links.add(linkTo(methodOn(CollectionOfPublicationsRESTController.class)
                    .getCollectionById(collectionId)).withSelfRel());

            links.forEach(responseDTO::add);

            return ResponseEntity.status(HttpStatus.OK).body(responseDTO);

        } catch (InstanceNotFoundException | EntityNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns the allowed HTTP methods for the {@code /{collectionId}} endpoint.
     *
     * @return HTTP 200 with the Allow header set to GET, OPTIONS
     */
    @RequestMapping(value = "/{collectionId}", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> optionsById() {
        return ResponseEntity.ok()
                .allow(HttpMethod.GET,
                        HttpMethod.OPTIONS)
                .build();
    }

    /**
     * Retrieves all currently public collections, enriched with a self-link
     * per collection and public HATEOAS navigational links.
     *
     * @return a {@link ResponseEntity} containing a list of
     * {@link PublicCollectionOfPublicationsDTO} and:
     * <ul>
     *     <li>{@code 200 OK} if successful</li>
     *     <li>{@code 500 INTERNAL SERVER ERROR} on unexpected failure</li>
     * </ul>
     */
    @GetMapping("/public/all")
    public ResponseEntity<List<PublicCollectionOfPublicationsDTO>>
    findAllPublicCollections() {

        try {

            List<CollectionOfPublications> collections =
                    collectionService.findAllPublicCollections();

            List<PublicCollectionOfPublicationsDTO> response =
                    collections.stream()
                            .map(collection -> {
                                String ownerName =
                                        collectionService.getUserName(
                                                collection.getOwnerId());

                                PublicCollectionOfPublicationsDTO dto =
                                        CollectionOfPublicationsMapper.toPublicDTO(
                                                collection,
                                                ownerName);

                                dto.add(linkTo(methodOn(CollectionOfPublicationsRESTController.class)
                                        .getCollectionById(collection.id().toString()))
                                        .withSelfRel());

                                return dto;
                            })
                            .toList();

            List<Link> links = linkProvider.getPublicLinks();
            response.forEach(dto -> links.forEach(dto::add));

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Retrieves all collections in the system.
     *
     * <p>This endpoint is restricted to administrative users only. The
     * requesting user is validated against the authorization policy before
     * any data is returned.</p>
     *
     * <p>No filtering is applied. All collections stored in the system are
     * returned as {@link ResponseCollectionOfPublicationsDTO} objects, each
     * enriched with a self-link and public HATEOAS navigational links.</p>
     *
     * @param userId the identifier of the requesting user; must not be {@code null}
     * @return a {@link ResponseEntity} containing a list of all collections and:
     * <ul>
     *     <li>{@code 200 OK} if the operation succeeds</li>
     *     <li>{@code 400 BAD REQUEST} if the user identifier is invalid</li>
     *     <li>{@code 403 FORBIDDEN} if the user is not authorized</li>
     *     <li>{@code 500 INTERNAL SERVER ERROR} if an unexpected error occurs</li>
     * </ul>
     */
    @GetMapping("/admin/all")
    public ResponseEntity<List<ResponseCollectionOfPublicationsDTO>> findAllCollections(
            @RequestParam String userId) {

        try {

            UserId userIdVO =
                    CollectionOfPublicationsMapper.toUserId(userId);

            List<CollectionOfPublications> collections =
                    collectionService.findAllCollections(userIdVO);

            List<ResponseCollectionOfPublicationsDTO> response =
                    collections.stream()
                            .map(collection -> {
                                ResponseCollectionOfPublicationsDTO dto =
                                        CollectionOfPublicationsMapper.toDTO(collection);

                                dto.add(linkTo(methodOn(CollectionOfPublicationsRESTController.class)
                                        .getCollectionById(collection.id().toString()))
                                        .withSelfRel());

                                return dto;
                            })
                            .toList();

            List<Link> links = linkProvider.getPublicLinks();
            response.forEach(dto -> links.forEach(dto::add));

            return ResponseEntity.status(HttpStatus.OK).body(response);

        } catch (IllegalArgumentException e) {

            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();

        } catch (AccessDeniedException e) {

            return ResponseEntity.status(HttpStatus.FORBIDDEN).build();

        } catch (Exception e) {

            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }

    /**
     * Returns the allowed HTTP methods for the {@code /admin/all} endpoint.
     *
     * <p>{@code OPTIONS} is always included. {@code GET} is included only if the
     * requesting user is authorized to view all collections.</p>
     *
     * @param userId the identifier of the requesting user; may be {@code null} for anonymous users
     * @return {@code 200 OK} with the {@code Allow} header reflecting the user's permissions;
     * {@code 404 Not Found} if the user does not exist;
     * {@code 400 Bad Request} if the user identifier is invalid
     */
    @RequestMapping(value = "/admin/all", method = RequestMethod.OPTIONS)
    public ResponseEntity<Void> optionsAdminAll(@RequestParam(required = false) String userId) {

        Set<HttpMethod> allowedMethods = new LinkedHashSet<>(Set.of(HttpMethod.OPTIONS));

        try {
            if (userId != null) {
                UserId userIdVO = CollectionOfPublicationsMapper.toUserId(userId);

                if (collectionService.canViewAllCollections(userIdVO)) {
                    allowedMethods.add(HttpMethod.GET);
                }
            }

            return ResponseEntity.ok()
                    .allow(allowedMethods.toArray(new HttpMethod[0]))
                    .build();

        } catch (UsernameNotFoundException e) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).build();
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).build();
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).build();
        }
    }
}