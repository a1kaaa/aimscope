cmake_minimum_required(VERSION 3.28)
project(aimcap C)

if(NOT CMAKE_BUILD_TYPE)
    set(CMAKE_BUILD_TYPE RelWithDebInfo)
endif()

set(CMAKE_C_STANDARD 11)
set(CMAKE_C_STANDARD_REQUIRED ON)
set(CMAKE_C_EXTENSIONS OFF)
add_compile_options(-Wall -Wextra -Werror)

# Le tampon circulaire
add_library(ring STATIC src/ring.c)
target_include_directories(ring PUBLIC include src)

# La capture de la souris : aimcap.dll
if(WIN32)
    add_library(aimcap SHARED src/aimcap_win.c)
    target_link_libraries(aimcap PRIVATE ring user32)
    target_compile_definitions(aimcap PRIVATE "AIMCAP_API=__declspec(dllexport)")
    set_target_properties(aimcap PROPERTIES PREFIX "") # aimcap.dll
    
    # L'outil qui mesure la souris, sans le jeu
    add_executable(aimcap-probe tools/probe.c)
    target_include_directories(aimcap-probe PRIVATE include)
    target_link_libraries(aimcap-probe PRIVATE aimcap user32)
endif()

# Les tests
enable_testing()
find_package(Threads REQUIRED)

add_executable(test_ring tests/test_ring.c)
target_link_libraries(test_ring PRIVATE ring Threads::Threads)
add_test(NAME ring COMMAND test_ring)
set_tests_properties(ring PROPERTIES TIMEOUT 60)